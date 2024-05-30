package com.view.VPNView.ui.settings.pricing

import android.os.Bundle
import android.util.Base64
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.MutableLiveData
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.limurse.iap.BillingClientConnectionListener
import com.limurse.iap.DataWrappers
import com.limurse.iap.IapConnector
import com.limurse.iap.SubscriptionServiceListener
import com.view.VPNView.R
import com.view.VPNView.ViewVpnApplication
import com.view.VPNView.databinding.FragmentPricingBinding
import com.view.VPNView.utils.SessionManager
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class PricingFragment : Fragment() {
    private lateinit var binding: FragmentPricingBinding

    val isBillingClientConnected: MutableLiveData<Boolean> = MutableLiveData()
    private val pricingAdapter = PricingAdapter()
    private lateinit var iapConnector: IapConnector

    @Inject
    lateinit var sessionManager: SessionManager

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
                binding.progressBar.visibility = View.GONE
            }

            override fun onSubscriptionPurchased(purchaseInfo: DataWrappers.PurchaseInfo) {/*
                showProgress(true)
                                val baseParam = BaseParam()
                                val loginData = baseApplication.getLoginData()
                                baseParam["purchaseState"] = purchaseInfo.purchaseState.toString()
                                baseParam["developerPayload"] = loginData?.userNumber ?: ""
                                baseParam["orderId"] = purchaseInfo.orderId.toString()
                                baseParam["packageName"] = purchaseInfo.accountIdentifiers.toString()
                                baseParam["purchaseToken"] = purchaseInfo.purchaseToken
                                baseParam["purchaseTime"] = purchaseInfo.purchaseTime.toString()
                                baseParam["signature"] = purchaseInfo.signature
                                baseParam["sku"] = purchaseInfo.sku
                                purchaseResponse(baseParam)*/
                ViewVpnApplication.vpnSdk?.loginWithUsername(
                    sessionManager.getUserName() ?: "", sessionManager.getUserPass() ?: ""
                )
                    ?.subscribe({ (accessToken, refreshToken, accountType, accountStatus, accessExpireEpoch, subEndEpoch, email) ->
                        sessionManager.setExpireEpoch(subEndEpoch.toString())
                        binding.progressBar.visibility = View.GONE
                    }) { throwable ->
                        Log.e("login throable", "enter button")
                        binding.progressBar.visibility = View.GONE
                    }
            }

            override fun onPricesUpdated(iapKeyPrices: Map<String, List<DataWrappers.ProductDetails>>) {
                binding.progressBar.visibility = View.GONE
            }

            override fun onPurchaseFailed(
                purchaseInfo: DataWrappers.PurchaseInfo?,
                billingResponseCode: Int?
            ) {
                binding.progressBar.visibility = View.GONE
            }
        })
        isBillingClientConnected.observe(viewLifecycleOwner) { connected ->
            when (connected) {
                true -> {
                    pricingAdapter.onItemClick = { item, position ->
                        sessionManager.getUserName()
                        binding.progressBar.visibility = View.VISIBLE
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
    }

}

fun String.encodeBase64(): String {
    return Base64.encodeToString(this.toByteArray(charset("UTF-8")), Base64.DEFAULT)
}