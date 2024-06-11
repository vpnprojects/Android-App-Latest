package com.view.VPNView.ui.settings.pricing

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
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
import com.gentlebreeze.vpn.sdk.sort.SortOrder
import com.gentlebreeze.vpn.sdk.sort.SortPop
import com.gentlebreeze.vpn.sdk.sort.SortPopOption
import com.google.android.material.snackbar.Snackbar
import com.limurse.iap.BillingClientConnectionListener
import com.limurse.iap.DataWrappers
import com.limurse.iap.IapConnector
import com.limurse.iap.SubscriptionServiceListener
import com.view.VPNView.R
import com.view.VPNView.ViewVpnApplication
import com.view.VPNView.databinding.FragmentPricingBinding
import com.view.VPNView.roomdatabase.PopViewModal
import com.view.VPNView.roomdatabaseforapplist.AppCustom
import com.view.VPNView.roomdatabaseforapplist.AppInfo
import com.view.VPNView.roomdatabaseforapplist.AppViewModal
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
    val popViewModel: PopViewModal by activityViewModels()
    val appViewModal: AppViewModal by activityViewModels()
    val appnamelist = mutableListOf<AppInfo>()
    val appiconlist = mutableListOf<Drawable>()
    private val pricingAdapter = PricingAdapter()
    private lateinit var iapConnector: IapConnector
    private var lastSelectedPlanCode = ""

    val billingListener = object : BillingClientConnectionListener {
        override fun onConnected(status: Boolean, billingResponseCode: Int) {
            isBillingClientConnected.value = status
            Log.e("onDestroy", "enter")
        }
    }
    val subscriptionListener = object : SubscriptionServiceListener {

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
            purchaseInfo: DataWrappers.PurchaseInfo?, billingResponseCode: Int?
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
    }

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
        binding.progressBar.visibility = View.GONE
        initClickListener()
        viewModel.isInSignUp = false
    }

    private fun initClickListener() {
        binding.backbuttonnpricing.setOnClickListener {
            findNavController().navigate(R.id.settingsFragment)
        }
        pricingAdapter.onRadioButtonClicked = {
            pricingAdapter.notifyDataSetChanged()
        }
        binding.oneYrLayout.setOnClickListener {
            binding.monthlyOneradio.isChecked = false
            binding.yearlyradio.isChecked = true
        }
        binding.oneMonLayout.setOnClickListener {
            binding.yearlyradio.isChecked = false
            binding.monthlyOneradio.isChecked = true
        }
        binding.monthlyOneradio.setOnClickListener {
            binding.yearlyradio.isChecked = false
            binding.monthlyOneradio.isChecked = true
        }
        binding.yearlyradio.setOnClickListener {
            binding.monthlyOneradio.isChecked = false
            binding.yearlyradio.isChecked = true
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
            binding.backbuttonnpricing.visibility = View.GONE
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        iapConnector.removeBillingClientConnectionListener(billingListener)
        iapConnector.removeSubscriptionListener(subscriptionListener)
        iapConnector.destroy()
        Log.e("onDestroy", "enter")
    }

    private fun initObserver() {
        iapConnector.addBillingClientConnectionListener(billingListener)
        iapConnector.addSubscriptionListener(subscriptionListener)
        isBillingClientConnected.observe(viewLifecycleOwner) { connected ->
            when (connected) {
                true -> {
                    pricingAdapter.onItemClick = { item, position ->
                        sessionManager.getUserName()
                        binding.progressBar.visibility = View.VISIBLE
                        lastSelectedPlanCode = item.planCode
                        pricingAdapter.notifyDataSetChanged()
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
                    //Toast.makeText(requireContext(), res.error, Toast.LENGTH_SHORT).show()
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
                sessionManager.setExpireEpoch(subEndEpoch.toString())
                sessionManager.setUserName(loginUserName)
                sessionManager.setUserPass(loginPassword)
                if (viewModel.isFromSignUp) {
                    fetchallpops()
                    insertapps()/*         findNavController().popBackStack()
                             findNavController().navigate(R.id.homeFragment)*/
                }
                binding.progressBar.visibility = View.GONE
                viewModel.isFromSignUp = false
            }) { throwable ->
                Log.e("login throable", "enter button")
                binding.progressBar.visibility = View.GONE
                Snackbar.make(
                    binding.root, "Some problem occurred with login", Snackbar.LENGTH_SHORT
                ).show()
            }
    }

    private fun fetchallpops() {
        ViewVpnApplication.vpnSdk?.fetchAllPops(
            SortPop(
                SortPopOption.COUNTRY, SortOrder.ASC
            )
        )?.onNext { vpnPopList ->
            val popentity = vpnPopList.map { pop ->
                com.view.VPNView.roomdatabase.VpnPopCustom(
                    name = pop.name,
                    city = pop.city,
                    country = pop.country,
                    countryCode = pop.countryCode,
                    latitude = pop.latitude,
                    longitude = pop.longitude,
                    serverCount = pop.serverCount,
                    isFav = false,
                    iscountryFav = false,
                    isserverconnected = false
                )
            }
            popViewModel.insert(popentity)
            popViewModel.isInsertCompleted.observe(viewLifecycleOwner) {
                if (it == true) {
                    requireActivity().runOnUiThread {
                        findNavController().popBackStack()
                        findNavController().navigate(R.id.homeFragment)
                    }
                }
            }
        }?.onError { throwable ->
            throwable.printStackTrace()
        }?.subscribe()
    }

    private fun insertapps() {
        val packageManager = requireContext().packageManager


        val packages = packageManager.getInstalledApplications(PackageManager.GET_META_DATA)
        for (packageInfo in packages) {
            val packageName = packageInfo.packageName

            val appname = getAppNameFromPackageName(requireContext(), packageName)
            val appIcon: Drawable? = try {
                packageManager.getApplicationIcon(packageName)
            } catch (e: PackageManager.NameNotFoundException) {
                // Handle the exception or provide a default icon
                // For example, use a system default icon or a custom default icon
                android.content.res.Resources.getSystem()
                    .getDrawable(android.R.drawable.sym_def_app_icon)
            }


            appiconlist.add(appIcon!!)
            appnamelist.add(AppInfo(appIcon, packageName, appname ?: "Unknown App"))
        }

        val applist = appnamelist.map { app ->
            AppCustom(
                packagename = app.packageName,
                appName = app.appName,
                appIcon = app.appIcon.toString()!!,
                isappselected = false
            )
        }

        Log.e("app", "${applist}")
        appViewModal.insertapps(applist)
    }

    fun getAppNameFromPackageName(context: Context, packageName: String): String? {
        val packageManager: PackageManager = context.packageManager
        val applicationInfo: ApplicationInfo? = try {
            packageManager.getApplicationInfo(packageName, 0)
        } catch (e: PackageManager.NameNotFoundException) {
            null
        }

        return applicationInfo?.loadLabel(packageManager)?.toString()

    }


}

fun String.encodeBase64(): String {
    return Base64.encodeToString(this.toByteArray(charset("UTF-8")), Base64.DEFAULT)
}
