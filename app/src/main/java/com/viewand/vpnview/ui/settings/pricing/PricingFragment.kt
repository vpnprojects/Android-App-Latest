package com.view.VPNView.ui.settings.pricing

import android.os.Bundle
import android.util.Base64
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.MutableLiveData
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.snackbar.Snackbar
import com.limurse.iap.BillingClientConnectionListener
import com.limurse.iap.DataWrappers
import com.limurse.iap.IapConnector
import com.limurse.iap.SubscriptionServiceListener
import com.view.VPNView.R
import com.view.VPNView.ViewVpnApplication
import com.view.VPNView.databinding.FragmentPricingBinding
import com.view.VPNView.utils.SessionManager
import com.viewand.vpnview.model.CusDbRes
import com.viewand.vpnview.model.Metadata
import com.viewand.vpnview.model.WLDbReqBody
import com.viewand.vpnview.model.WLSbRes
import com.viewand.vpnview.ui.signup.SignupViewModel
import dagger.hilt.android.AndroidEntryPoint
import java.text.SimpleDateFormat
import java.util.Calendar
import javax.inject.Inject

@AndroidEntryPoint
class PricingFragment : Fragment() {
    private lateinit var binding: FragmentPricingBinding

    val isBillingClientConnected: MutableLiveData<Boolean> = MutableLiveData()
    private val pricingAdapter = PricingAdapter()
    private lateinit var iapConnector: IapConnector
    private var lastSelectedPlanCode = ""

    @Inject
    lateinit var sessionManager: SessionManager
    val viewModel: SignupViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        binding = FragmentPricingBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initView()
        initData()
        initObserver()
        initClickListener()
    }

    private fun initClickListener() {
        binding.backbuttonnpricing.setOnClickListener {
            findNavController().navigate(R.id.settingsFragment)
        }
        pricingAdapter.onRadioButtonClicked = {
            pricingAdapter.notifyDataSetChanged()
        }
    }

    private fun initData() {
        val plansList = listOf(
            PlanData(title = "Basic", price = "4.99", month = "1 Month", planCode = "1month"),
            PlanData(title = "Standard", price = "20.99", month = "12 Month", planCode = "12month"),
        )
        iapConnector = IapConnector(
            context = requireContext(),
            nonConsumableKeys = listOf(),
            consumableKeys = listOf(),
            subscriptionKeys = listOf("1month", "12month"),
            key = getString(R.string.licenseKey),
            enableLogging = true
        )
        pricingAdapter.initData(plansList)
    }

    private fun initView() {
        if (viewModel.isFromSignUp) {
            binding.pricingtext.text = "Complete purchase to continue"
            binding.backbuttonnpricing.visibility = View.GONE
        }
        with(binding.purchaseRecycler) {
            layoutManager = LinearLayoutManager(
                binding.root.context, RecyclerView.VERTICAL, false
            )
            adapter = pricingAdapter
            setHasFixedSize(true)
            addItemDecoration(
                DividerItemDecoration(requireContext(), DividerItemDecoration.VERTICAL)
            )
        }
    }

    private fun initObserver() {
        iapConnector.addBillingClientConnectionListener(object : BillingClientConnectionListener {
            override fun onConnected(status: Boolean, billingResponseCode: Int) {
                isBillingClientConnected.value = status
            }
        })

        iapConnector.addSubscriptionListener(object : SubscriptionServiceListener {

            override fun onSubscriptionRestored(purchaseInfo: DataWrappers.PurchaseInfo) {
                //binding.progressBar.visibility = View.GONE
            }

            override fun onSubscriptionPurchased(purchaseInfo: DataWrappers.PurchaseInfo) {
                if (viewModel.isFromSignUp) {
                    registerUser()
                } else {
                    callLogin()
                }
            }

            override fun onPricesUpdated(iapKeyPrices: Map<String, List<DataWrappers.ProductDetails>>) {
                //binding.progressBar.visibility = View.GONE
            }

            override fun onPurchaseFailed(
                purchaseInfo: DataWrappers.PurchaseInfo?,
                billingResponseCode: Int?
            ) {
                if (purchaseInfo == null) {
                    binding.progressBar.visibility = View.GONE
                }
                if (purchaseInfo?.purchaseState == 1) {
                    if (viewModel.isFromSignUp) {
                        registerUser()
                    } else {
                        callLogin()
                    }
                }
            }
        })
        isBillingClientConnected.observe(viewLifecycleOwner) { connected ->
            when (connected) {
                true -> {
                    pricingAdapter.onItemClick = { item, position ->
                        sessionManager.getUserName()
                        binding.progressBar.visibility = View.VISIBLE
                        lastSelectedPlanCode = item.planCode
                        iapConnector.subscribe(
                            requireActivity(),
                            item.planCode,
                            "${sessionManager.getUserName()}".encodeBase64()
                        )
                    }
                }

                else -> {}
            }
        }
        viewModel.signUpResponseCusDb.observe(viewLifecycleOwner) { res ->
            if (res.message.contains("success")) {
                //Toast.makeText(requireContext(), "Sign up successful", Toast.LENGTH_SHORT).show()
                callLogin()
            } else {
                if (res.message.isNotEmpty()) {
                    Toast.makeText(requireContext(), res.message, Toast.LENGTH_SHORT).show()
                }
                //binding.progressBar.visibility = View.GONE
            }
            viewModel.signUpResponseCusDb.postValue(CusDbRes(message = ""))
        }
        viewModel.signUpResponseWlDb.observe(viewLifecycleOwner) { res ->
            if (res.custId != 1 && res.custId != -1) {
                if (res.error.isNotEmpty()) {
                    Toast.makeText(requireContext(), res.error, Toast.LENGTH_SHORT).show()
                    //binding.progressBar.visibility = View.GONE
                }
                viewModel.signUpResponseWlDb.postValue(WLSbRes(custId = -1))
            }
        }
    }

    private fun registerUser() {
        binding.progressBar.visibility = View.VISIBLE
        val monthCount = if (lastSelectedPlanCode == "1month") 1 else 12
        val cal = Calendar.getInstance().apply {
            add(Calendar.MONTH, monthCount)
        }
        val closeDa = SimpleDateFormat("yyyy-MM-dd").format(cal.time)
        viewModel.callBothSignUpApi(
            WLDbReqBody(
                acctGroupId = 2884,
                custPassword = viewModel.tempPass,
                custUserId = viewModel.tempUserName,
                closeDate = closeDa,
                metadata = Metadata(
                    emailAddress = viewModel.tempUserName,
                    subscriptionPlanName = lastSelectedPlanCode
                ),
                plansInfo = null
            ), lastSelectedPlanCode
        )
    }

    fun callLogin() {
        val loginUserName =
            if (viewModel.isFromSignUp) viewModel.tempUserName else sessionManager.getUserName()
                ?: ""
        val loginPassword =
            if (viewModel.isFromSignUp) viewModel.tempPass else sessionManager.getUserPass() ?: ""
        ViewVpnApplication.vpnSdk?.loginWithUsername(loginUserName, loginPassword)
            ?.subscribe({ (accessToken, refreshToken, accountType, accountStatus, accessExpireEpoch, subEndEpoch, email) ->
                sessionManager.setExpireEpoch(subEndEpoch.toString())
                binding.progressBar.visibility = View.GONE
                if (viewModel.isFromSignUp) {
                    findNavController().popBackStack()
                    findNavController().navigate(R.id.homeFragment)
                }
                sessionManager.setExpireEpoch(subEndEpoch.toString())
                sessionManager.setUserName(loginUserName)
                sessionManager.setUserPass(loginPassword)
                viewModel.isFromSignUp = false
            }) { throwable ->
                Log.e("login throable", "enter button")
                binding.progressBar.visibility = View.GONE
                Snackbar.make(
                    binding.root, "Some problem occurred with login", Snackbar.LENGTH_SHORT
                ).show()
            }
    }


}

fun String.encodeBase64(): String {
    return Base64.encodeToString(this.toByteArray(charset("UTF-8")), Base64.DEFAULT)
}