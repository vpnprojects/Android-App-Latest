package com.view.VPNView.ui.settings.pricing

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import android.os.Bundle
import android.util.Base64
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.gentlebreeze.vpn.sdk.sort.SortOrder
import com.gentlebreeze.vpn.sdk.sort.SortPop
import com.gentlebreeze.vpn.sdk.sort.SortPopOption
import com.google.android.material.snackbar.Snackbar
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
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import javax.inject.Inject

@AndroidEntryPoint
class PricingFragment : Fragment(), PurchasesUpdatedListener {
    private lateinit var binding: FragmentPricingBinding
    val popViewModel: PopViewModal by activityViewModels()
    val appViewModal: AppViewModal by activityViewModels()
    val appnamelist = mutableListOf<AppInfo>()
    val appiconlist = mutableListOf<Drawable>()
    private var lastSelectedPlanCode = ""
    private var billingClient: BillingClient? = null
    private var inAppListAndroid: ProductDetails? = null
    private var billingSetupFinished = false

    @Inject
    lateinit var sessionManager: SessionManager
    val viewModel: SignupViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ) = FragmentPricingBinding.inflate(inflater, container, false).also { binding = it }.root

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initView()
        initData()
        initObserver()
        binding.progressBar.visibility = View.GONE
        initClickListener()
        viewModel.isInSignUp = false
        startBillingClient()
    }

    private fun initClickListener() {
        binding.backbuttonnpricing.setOnClickListener {
            findNavController().navigate(R.id.settingsFragment)
        }
        binding.oneYrLayout.setOnClickListener {
            binding.monthlyOneradio.isChecked = false
            binding.yearlyradio.isChecked = true
            lastSelectedPlanCode = "12month"
            queryProductsAndroid("12month")
        }
        binding.yearlyradio.setOnClickListener {
            binding.monthlyOneradio.isChecked = false
            binding.yearlyradio.isChecked = true
            lastSelectedPlanCode = "12month"
            queryProductsAndroid("12month")
        }
        binding.oneMonLayout.setOnClickListener {
            binding.yearlyradio.isChecked = false
            binding.monthlyOneradio.isChecked = true
            lastSelectedPlanCode = "1month"
            queryProductsAndroid("1month")
        }
        binding.monthlyOneradio.setOnClickListener {
            binding.yearlyradio.isChecked = false
            binding.monthlyOneradio.isChecked = true
            lastSelectedPlanCode = "1month"
            queryProductsAndroid("1month")
        }

    }

    private fun initData() {
        getString(R.string.licenseKey)
    }

    private fun initView() {
        if (viewModel.isFromSignUp) {
            binding.backbuttonnpricing.visibility = View.GONE
        }
    }
    private fun startBillingClient() {
        billingClient = BillingClient.newBuilder(requireContext()).enablePendingPurchases()
            .setListener(this@PricingFragment).build()
        billingClient?.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(billingResult: BillingResult) {
                if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                    billingSetupFinished = true
                }
            }

            override fun onBillingServiceDisconnected() {}
        })
    }

    private fun queryProductsAndroid(skuItem: String) {
        billingClient?.queryProductDetailsAsync(
            QueryProductDetailsParams.newBuilder().setProductList(
                listOf(
                    QueryProductDetailsParams.Product.newBuilder().setProductId(skuItem)
                        .setProductType(BillingClient.ProductType.SUBS).build()
                )
            ).build()
        ) { _, productDetailsList ->
            requireActivity().runOnUiThread {
                inAppListAndroid = productDetailsList[0]
                initInAppPurchase()
            }
        }
    }

    override fun onPurchasesUpdated(billingResult: BillingResult, list: MutableList<Purchase>?) {
        if (billingResult.responseCode == BillingClient.BillingResponseCode.OK && list != null) {
            for (purchase in list) {
                handlePurchaseAndroid(purchase)
            }
        } else if (billingResult.responseCode == BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED && list != null) {
            for (purchase in list) {
                handlePurchaseAndroid(purchase)
            }
        }
    }

    private fun initInAppPurchase() {
        val productDetailsParamsList = listOf(
            BillingFlowParams.ProductDetailsParams.newBuilder()
                .setProductDetails(inAppListAndroid!!).setOfferToken(
                    inAppListAndroid?.subscriptionOfferDetails?.get(0)?.offerToken ?: ""
                ).build()
        )
        val billingFlowParams =
            BillingFlowParams.newBuilder().setProductDetailsParamsList(productDetailsParamsList)
                .setObfuscatedAccountId("${sessionManager.getUserName()}".encodeBase64()).build()
        billingClient?.launchBillingFlow(requireActivity(), billingFlowParams)
    }

    private fun handlePurchaseAndroid(purchase: Purchase) {
        if (purchase.purchaseState == Purchase.PurchaseState.PURCHASED) {
            if (!purchase.isAcknowledged) {
                binding.progressBar.visibility = View.VISIBLE

                billingClient?.acknowledgePurchase(
                    AcknowledgePurchaseParams.newBuilder().setPurchaseToken(purchase.purchaseToken)
                        .build()
                ) { _: BillingResult? ->
                    CoroutineScope(Dispatchers.Main).launch {
                        if (viewModel.isFromSignUp) {
                            registerUser()
                        } else {
                            callLogin()
                        }
                    }
                }
            }
        }
    }

    private fun initObserver() {
        viewModel.signUpResponseCusDb.observe(viewLifecycleOwner) { res ->
            if (res.message.contains("success")) {
                callLogin()
            } else {
                if (res.message.isNotEmpty()) {
                    Toast.makeText(requireContext(), res.message, Toast.LENGTH_SHORT).show()
                }
            }
            viewModel.signUpResponseCusDb.postValue(CusDbRes(message = ""))
        }
        viewModel.signUpResponseWlDb.observe(viewLifecycleOwner) { res ->
            if (res.custId != 1 && res.custId != -1) {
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

    private fun callLogin() {
        val loginUserName =
            if (viewModel.isFromSignUp) viewModel.tempUserName else sessionManager.getUserName()
                ?: ""
        val loginPassword =
            if (viewModel.isFromSignUp) viewModel.tempPass else sessionManager.getUserPass() ?: ""
        ViewVpnApplication.vpnSdk?.loginWithUsername(loginUserName, loginPassword)
            ?.subscribe({ (_, _, _, _, _, subEndEpoch, _) ->
                sessionManager.setExpireEpoch(subEndEpoch.toString())
                sessionManager.setUserName(loginUserName)
                sessionManager.setUserPass(loginPassword)
                if (viewModel.isFromSignUp) {
                    fetchallpops()
                    insertapps()
                }
                binding.progressBar.visibility = View.GONE
                viewModel.isFromSignUp = false
                findNavController().popBackStack()
                findNavController().navigate(R.id.homeFragment)
            }) {
                binding.progressBar.visibility = View.GONE
                if (viewModel.isFromSignUp) {
                    Snackbar.make(
                        binding.root, "Some problem occurred with login", Snackbar.LENGTH_SHORT
                    ).show()
                }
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
                appIcon = app.appIcon.toString(),
                isappselected = false
            )
        }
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
