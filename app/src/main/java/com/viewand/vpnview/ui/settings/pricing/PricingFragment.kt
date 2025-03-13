package com.view.VPNView.ui.settings.pricing

import android.app.Dialog
import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.Drawable
import android.os.Bundle
import android.util.Base64
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import com.android.billingclient.api.queryProductDetails
import com.gentlebreeze.vpn.sdk.sort.SortOrder
import com.gentlebreeze.vpn.sdk.sort.SortPop
import com.gentlebreeze.vpn.sdk.sort.SortPopOption
import com.google.android.material.snackbar.Snackbar
import com.view.VPNView.R
import com.view.VPNView.ViewVpnApplication
import com.view.VPNView.databinding.FragmentPricingBinding
import com.view.VPNView.databinding.PopupPaymentBinding
import com.view.VPNView.roomdatabase.PopViewModal
import com.view.VPNView.roomdatabaseforapplist.AppCustom
import com.view.VPNView.roomdatabaseforapplist.AppInfo
import com.view.VPNView.roomdatabaseforapplist.AppViewModal
import com.view.VPNView.utils.SessionManager
import com.viewand.vpnview.model.CusDbRes
import com.viewand.vpnview.model.OldPurchaseTokenRes
import com.viewand.vpnview.model.WLDbReqBody
import com.viewand.vpnview.model.WLSbRes
import com.viewand.vpnview.ui.signup.SignupViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import javax.inject.Inject

@AndroidEntryPoint
class PricingFragment : Fragment(), PurchasesUpdatedListener {
    private lateinit var binding: FragmentPricingBinding
    val popViewModel: PopViewModal by activityViewModels()
    val appViewModal: AppViewModal by activityViewModels()
    lateinit var popupFeedbackDialog: Dialog

    val appnamelist = mutableListOf<AppInfo>()
    val appiconlist = mutableListOf<Drawable>()
    private var lastSelectedPlanCode = ""
    private var billingClient: BillingClient? = null
    private var billingSetupFinished = false

    @Inject
    lateinit var sessionManager: SessionManager
    val viewModel: SignupViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ) = FragmentPricingBinding.inflate(inflater, container, false).also { binding = it }.root

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        startBillingClient()
        initView()
        initData()
        initObserver()
        //binding.progressBar.visibility = View.GONE
        popupFeedbackDialog.dismiss()
        initClickListener()
        viewModel.isInSignUp = false
    }

    private fun initClickListener() {
        binding.backbuttonnpricing.setOnClickListener {
            findNavController().navigate(R.id.settingsFragment)
        }
        binding.oneYrLayout.setOnClickListener {
            binding.monthlyOneradio.isChecked = false
            binding.yearlyradio.isChecked = true
            lastSelectedPlanCode = "12month"
            enableDisable(false)
            userExistApiCall("12month")
        }
        binding.yearlyradio.setOnClickListener {
            binding.monthlyOneradio.isChecked = false
            binding.yearlyradio.isChecked = true
            lastSelectedPlanCode = "12month"
            enableDisable(false)
            userExistApiCall("12month")
        }
        binding.oneMonLayout.setOnClickListener {
            binding.yearlyradio.isChecked = false
            binding.monthlyOneradio.isChecked = true
            lastSelectedPlanCode = "1month"
            enableDisable(false)
            userExistApiCall("1month")
        }
        binding.monthlyOneradio.setOnClickListener {
            binding.yearlyradio.isChecked = false
            binding.monthlyOneradio.isChecked = true
            lastSelectedPlanCode = "1month"
            enableDisable(false)
            userExistApiCall("1month")
        }

    }

    private fun enableDisable(isEnabled: Boolean) {
        if (isEnabled) {
            //binding.progressBar.visibility = View.GONE
            popupFeedbackDialog.dismiss()
        }
        binding.oneYrLayout.isEnabled = isEnabled
        binding.oneYrLayout.isClickable = isEnabled
        binding.yearlyradio.isEnabled = isEnabled
        binding.yearlyradio.isClickable = isEnabled
        binding.oneMonLayout.isEnabled = isEnabled
        binding.oneMonLayout.isClickable = isEnabled
        binding.monthlyOneradio.isEnabled = isEnabled
        binding.monthlyOneradio.isClickable = isEnabled
    }

    private fun initData() {
        getString(R.string.licenseKey)
    }

    private fun initView() {
        popupFeedbackDialog = Dialog(requireContext())
        if (viewModel.isFromSignUp) {
            binding.backbuttonnpricing.visibility = View.GONE
        }
    }

    private fun setPriceOfItems() {
        var oneMonthPrice = ""
        var oneYearPrice = ""
        CoroutineScope(Dispatchers.IO).launch {
            withContext(Dispatchers.IO){
                val prodList = billingClient?.queryProductDetails(
                    QueryProductDetailsParams.newBuilder().setProductList(
                        listOf(
                            QueryProductDetailsParams.Product.newBuilder().setProductId("1month")
                                .setProductType(BillingClient.ProductType.SUBS).build(),
                            QueryProductDetailsParams.Product.newBuilder().setProductId("12month")
                                .setProductType(BillingClient.ProductType.SUBS).build()
                        )
                    ).build()
                )?.productDetailsList
                if (!prodList.isNullOrEmpty()) {
                    oneMonthPrice =
                        prodList[1].subscriptionOfferDetails?.firstOrNull()?.pricingPhases?.pricingPhaseList?.firstOrNull()?.formattedPrice.toString()
                    oneYearPrice =
                        prodList[0].subscriptionOfferDetails?.firstOrNull()?.pricingPhases?.pricingPhaseList?.firstOrNull()?.formattedPrice.toString()
                }
            }
        }.invokeOnCompletion {
            CoroutineScope(Dispatchers.Main).launch {
                binding.priceTvOneYr.text =
                    "${oneYearPrice} for a full 12 months.\nOur Best Value Option."
                binding.priceTvMonth.text = "${oneMonthPrice}/month"
            }
        }
    }


    private fun userExistApiCall(skuId: String) {
        //binding.progressBar.visibility = View.VISIBLE
        //feedbackSubmitSuccessPopUp()
        val userName = if (viewModel.isFromSignUp) {
            viewModel.tempUserName
        } else {
            sessionManager.getUserName()
        }
        CoroutineScope(Dispatchers.IO).launch {
            billingClient?.queryPurchasesAsync(
                QueryPurchasesParams.newBuilder().setProductType(BillingClient.ProductType.SUBS)
                    .build()
            ) { _, purchasesList ->
                CoroutineScope(Dispatchers.Main).launch {
                    if (purchasesList.isNotEmpty() && viewModel.isFromSignUp) {
                        Toast.makeText(
                            requireContext(),
                            "You already have an active subscription",
                            Toast.LENGTH_SHORT
                        ).show()
                        enableDisable(true)
                    } else {
                        viewModel.checkIfUserExists(userName).observe(viewLifecycleOwner) { res ->
                            if (res.apiStatus != -1) {
                                if (res.apiStatus == 222) {
                                    enableDisable(true)
                                    Toast.makeText(
                                        requireContext(),
                                        "Query Purchase Check User : Failed to connect to server",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                    //binding.progressBar.visibility = View.GONE
                                    popupFeedbackDialog.dismiss()
                                } else {
                                    initInAppPurchase(skuId)
                                }
                            } else {
                                Toast.makeText(
                                    requireContext(),
                                    "Query Purchase Check User : " + res.toString(),
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    }
                }
            }
        }
    }
    private fun startBillingClient() {
        billingClient = BillingClient.newBuilder(requireContext()).enablePendingPurchases()
            .setListener(this@PricingFragment).build()
        billingClient?.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(billingResult: BillingResult) {
                if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                    billingSetupFinished = true
                    setPriceOfItems()
                }
            }

            override fun onBillingServiceDisconnected() {}
        })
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
        } else {
            enableDisable(true)
        }
    }

    private fun initInAppPurchase(skuId: String) {
        CoroutineScope(Dispatchers.IO).launch {
            val inAppListAndroid = billingClient?.queryProductDetails(
                QueryProductDetailsParams.newBuilder().setProductList(
                    listOf(
                        QueryProductDetailsParams.Product.newBuilder().setProductId(skuId)
                            .setProductType(BillingClient.ProductType.SUBS).build()
                    )
                ).build()
            )?.productDetailsList
            if (!inAppListAndroid.isNullOrEmpty()) {
                CoroutineScope(Dispatchers.Main).launch {
                    val productDetailsParamsList = listOf(
                        BillingFlowParams.ProductDetailsParams.newBuilder()
                            .setProductDetails(inAppListAndroid.firstOrNull()!!).setOfferToken(
                                inAppListAndroid.firstOrNull()?.subscriptionOfferDetails?.get(0)?.offerToken
                                    ?: ""
                            ).build()
                    )
                    val billingFlowParams = BillingFlowParams.newBuilder()
                    if (viewModel.tempPurchaseToken != "none" && viewModel.tempPurchaseToken.isNotEmpty()) {
                        if (skuId != sessionManager.getSubsPlanName()) {
                            billingFlowParams.setSubscriptionUpdateParams(
                                BillingFlowParams.SubscriptionUpdateParams.newBuilder()
                                    .setOldPurchaseToken(viewModel.tempPurchaseToken)
                                    .setSubscriptionReplacementMode(
                                        BillingFlowParams.SubscriptionUpdateParams.ReplacementMode.DEFERRED
                                    ).build()
                            )
                        } else {
                            Toast.makeText(
                                requireContext(),
                                "You are already subscribed to this item",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    } else {
                        //  Toast.makeText(requireContext(), "purchase token empty", Toast.LENGTH_SHORT).show()
                    }
                    billingFlowParams.setProductDetailsParamsList(productDetailsParamsList)
                        .setObfuscatedAccountId(sessionManager.getUserName().encodeBase64())
                    billingClient?.launchBillingFlow(requireActivity(), billingFlowParams.build())
                    viewModel.customerExistence.postValue(WLSbRes(apiStatus = -1))
                }
            } else {
                Toast.makeText(requireContext(), "inapp list empty", Toast.LENGTH_SHORT).show()
                enableDisable(true)
            }
        }
    }

    private fun handlePurchaseAndroid(purchase: Purchase) {
        if (purchase.purchaseState == Purchase.PurchaseState.PURCHASED) {
            if (!purchase.isAcknowledged) {
                //binding.progressBar.visibility = View.VISIBLE
                feedbackSubmitSuccessPopUp()

                billingClient?.acknowledgePurchase(
                    AcknowledgePurchaseParams.newBuilder().setPurchaseToken(purchase.purchaseToken)
                        .build()
                ) { _: BillingResult? ->
                    CoroutineScope(Dispatchers.Main).launch {
                        if (viewModel.isFromSignUp) {
                            registerUser(purchase.purchaseToken)
                        } else {
                            updateUser(purchase.purchaseToken)
                        }
                        sessionManager.setSubsPlanName(lastSelectedPlanCode)
                    }
                }
            }
        }
    }

    private fun updateUser(purchaseToken: String) {
        val userName = viewModel.tempUserName.ifEmpty { sessionManager.getUserName() }
        viewModel.updateOldPurchaseToken(userName = userName, oldPurchaseToken = purchaseToken)
    }

    private fun initObserver() {
        viewModel.signUpResponseCusDb.observe(viewLifecycleOwner) { res ->
            if (res.message.contains("success")) {
                callLogin()
            } else {
                if (res.message.isNotEmpty()) {
                    enableDisable(true)
                    Toast.makeText(requireContext(), res.message, Toast.LENGTH_SHORT).show()
                }
            }
            viewModel.signUpResponseCusDb.postValue(CusDbRes(message = ""))
        }
        viewModel.signUpResponseWlDb.observe(viewLifecycleOwner) { res ->
            if (res.apiStatus == -1) {
                Toast.makeText(requireContext(), res.toString(), Toast.LENGTH_SHORT).show()
                viewModel.signUpResponseWlDb.postValue(WLSbRes(apiStatus = 0))
                enableDisable(true)
            }
        }

        viewModel.oldPurchaseTokenRes.observe(viewLifecycleOwner) { res ->
            if (res.responseCode == 1) {
                viewModel.oldPurchaseTokenRes.postValue(OldPurchaseTokenRes(responseCode = -1))
                callLogin()
            }
        }
    }

    private fun registerUser(purchaseToken: String) {
        //binding.progressBar.visibility = View.VISIBLE
        feedbackSubmitSuccessPopUp()
        val monthCount = if (lastSelectedPlanCode == "1month") 1 else 12
        val closeDa = SimpleDateFormat("yyyy-MM-dd").format(
            Calendar.getInstance().apply { add(Calendar.MONTH, monthCount) }.time
        )
        val userName = viewModel.tempUserName.ifEmpty { sessionManager.getUserName() }
        val passWord = viewModel.tempPass.ifEmpty { sessionManager.getUserPass() }

        viewModel.tempMetadata["email_address"] = userName
        viewModel.tempMetadata["old_purchase_token"] = purchaseToken
        viewModel.tempMetadata["subscription_plan_name"] = lastSelectedPlanCode
        viewModel.callBothSignUpApi(
            WLDbReqBody(
                acctGroupId = 2884, custPassword = passWord, custUserId = userName,
                closeDate = closeDa, metadata = viewModel.tempMetadata,
                plansInfo = null
            ),
            lastSelectedPlanCode, purchaseToken,
        )
    }

    private fun callLogin() {
        val loginUserName =
            if (viewModel.isFromSignUp) viewModel.tempUserName else sessionManager.getUserName()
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
                enableDisable(true)
                //binding.progressBar.visibility = View.GONE
                popupFeedbackDialog.dismiss()
                viewModel.isFromSignUp = false
                findNavController().popBackStack()
                findNavController().navigate(R.id.homeFragment)
            }) {
                //binding.progressBar.visibility = View.GONE
                popupFeedbackDialog.dismiss()
                if (viewModel.isFromSignUp) {
                    Snackbar.make(
                        binding.root,
                        "Some problem occurred with login : ${it.message}",
                        Snackbar.LENGTH_SHORT
                    ).show()
                    enableDisable(true)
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
    private fun feedbackSubmitSuccessPopUp() {
        //popupFeedbackDialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        //popupFeedbackDialog.setCancelable(false)
        //popupFeedbackDialog.setCanceledOnTouchOutside(false)
        var innerbinding: PopupPaymentBinding

        popupFeedbackDialog.setContentView(
            PopupPaymentBinding.inflate(layoutInflater).also { innerbinding = it }.root
        )
        popupFeedbackDialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        popupFeedbackDialog.window?.setLayout(
            WindowManager.LayoutParams.WRAP_CONTENT, WindowManager.LayoutParams.WRAP_CONTENT
        )
        /* innerbinding.okButton.setOnClickListener {
             popupFeedbackDialog.dismiss()
         }*/
        popupFeedbackDialog.show()
    }

}

fun String.encodeBase64(): String {
    return Base64.encodeToString(this.toByteArray(charset("UTF-8")), Base64.DEFAULT)
}
