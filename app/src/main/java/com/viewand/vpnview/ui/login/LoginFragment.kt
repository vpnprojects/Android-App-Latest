package com.view.VPNView.ui.login

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.content.res.Resources
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Bundle
import android.text.InputType
import android.util.DisplayMetrics
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.view.updateLayoutParams
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.gentlebreeze.vpn.sdk.model.VpnConnectionProtocolOptions
import com.gentlebreeze.vpn.sdk.sort.SortOrder
import com.gentlebreeze.vpn.sdk.sort.SortPop
import com.gentlebreeze.vpn.sdk.sort.SortPopOption
import com.google.android.material.snackbar.Snackbar
import com.view.VPNView.R
import com.view.VPNView.ViewVpnApplication
import com.view.VPNView.databinding.FragmentLoginBinding
import com.view.VPNView.roomdatabase.PopViewModal
import com.view.VPNView.roomdatabaseforapplist.AppCustom
import com.view.VPNView.roomdatabaseforapplist.AppInfo
import com.view.VPNView.roomdatabaseforapplist.AppViewModal
import com.view.VPNView.utils.SessionManager
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject


@AndroidEntryPoint
class LoginFragment : Fragment() {
    private lateinit var binding: FragmentLoginBinding
    private var isPasswordVisible = false
    val appnamelist = mutableListOf<AppInfo>()
    val appiconlist = mutableListOf<Drawable>()
    val appViewModal: AppViewModal by activityViewModels()

    val viewModel: PopViewModal by activityViewModels()
    var isprogressbarvisible = false

    @Inject
    lateinit var sessionManager: SessionManager
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentLoginBinding.inflate(inflater, container, false)
        return binding.root
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {

        super.onViewCreated(view, savedInstanceState)
        Log.e("enter", "enter view")

        binding.passwordvisibility.setOnClickListener {
            isPasswordVisible = !isPasswordVisible
            togglePasswordVisibility()
        }
        binding.accountdetails.setOnClickListener {
            gotoForgotPassUrl()
        }
        binding.signup.setOnClickListener {
            //gotowebsite()
            findNavController().navigate(R.id.signUpFragment)
        }
        binding.privacypolicy.setOnClickListener {
            gotoPrivacyPolicywebsite()
        }
        binding.termsAndConditionsText.setOnClickListener {
            gotoTermsAndConditionwebsite()
        }
        binding.loginbutton.setOnClickListener {
            if (binding.emailET.text.isEmpty() || binding.passwordedit.text.isEmpty()) {
                binding.emailemptywarning.visibility = View.VISIBLE
                binding.passwordemptywaringin.visibility = View.VISIBLE
                isprogressbarvisible = true

                val toast = Toast(context)
                toast.duration = Toast.LENGTH_SHORT
                toast.view = layoutInflater.inflate(R.layout.layout_toast, null)
                toast.show()
            } else {
                binding.emailemptywarning.visibility = View.INVISIBLE
                binding.passwordemptywaringin.visibility = View.INVISIBLE
                isprogressbarvisible = false

            }
            Log.e("enter", "enter button")
            if (isprogressbarvisible == false) {
                binding.progress.visibility = View.VISIBLE
                isprogressbarvisible = true
            }
            ViewVpnApplication.vpnSdk?.loginWithUsername(
                binding.emailET.text.toString(), binding.passwordedit.text.toString()
            )
                ?.subscribe({ (accessToken, refreshToken, accountType, accountStatus, accessExpireEpoch, subEndEpoch, email) ->
                    Log.e("login subsribe", "enter button")
                    sessionManager.setExpireEpoch(subEndEpoch.toString())
                    sessionManager.setUserName(binding.emailET.text.toString())
                    sessionManager.setUserPass(binding.passwordedit.text.toString())
                    fetchallpops()
                    insertapps()
                    if (isprogressbarvisible) {
                        binding.progress.visibility = View.GONE
                        isprogressbarvisible = false
                    }
                })
                { throwable ->
                    Log.e("login throable", "enter button")

                    throwable.printStackTrace()
                    Snackbar.make(
                        binding.root,
                        "Some problem occurred with login",
                        Snackbar.LENGTH_SHORT
                    ).show()
                }
        }
        initView()
    }

    private fun initView() {
   /*     val metrices = Resources.getSystem().displayMetrics.widthPixels;
        val ratio = 317.0 / 1877.0
        val windowHeight = metrices * ratio
        binding.bottomImage.updateLayoutParams { height = (windowHeight * ratio).toInt() }*/
        val displayMetrics = DisplayMetrics()
        val ratio = (376.0 / 1877.0) * 100
        val windowHeight = displayMetrics.heightPixels
        binding.bottomImage.updateLayoutParams { height = (windowHeight * ratio).toInt() }
    }

    private fun gotowebsite() {
        val websiteUrl = "https://www.wlvpn.com/" // Replace with the URL you want to open
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(websiteUrl))
        startActivity(intent)
    }
    private fun gotoForgotPassUrl() {
        val websiteUrl = "https://www.vpnview.com/my-account/lost-password/" // Replace with the URL you want to open
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(websiteUrl))
        startActivity(intent)
    }
    private fun gotoPrivacyPolicywebsite() {
        val websiteUrl = "https://www.vpnview.com/privacy-policy"
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(websiteUrl))
        startActivity(intent)
    }

    private fun gotoTermsAndConditionwebsite() {
        val websiteUrl = "https://www.vpnview.com/terms-and-conditions"
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(websiteUrl))
        startActivity(intent)
    }

    private fun togglePasswordVisibility() {
        if (isPasswordVisible) {
            // Show password
            binding.passwordedit.inputType = InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
            binding.passwordvisibility.setImageResource(R.drawable.eyeopen) // Change to closed eye icon
        } else {
            // Hide password
            binding.passwordedit.inputType =
                InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
            binding.passwordvisibility.setImageResource(R.drawable.eye) // Change to open eye icon
        }
        binding.passwordedit.setSelection(binding.passwordedit.text.length)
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
            viewModel.insert(popentity)
            viewModel.isInsertCompleted.observe(viewLifecycleOwner) {
                if (it == true) {
                    requireActivity().runOnUiThread {
                        findNavController().navigate(R.id.homeFragment)
                    }
                }
            }
        }?.onError { throwable ->
            throwable.printStackTrace()
        }?.subscribe()
    }

    private fun fetchpopbyvpnprotocol() {
        ViewVpnApplication.vpnSdk?.fetchPopsByCountryQueryAndVpnProtocol(
            "", VpnConnectionProtocolOptions.OPENVPN.toString()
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
            viewModel.insert(popentity)
            viewModel.isInsertCompleted.observe(viewLifecycleOwner) {
                if (it == true) {
                    requireActivity().runOnUiThread {
                        findNavController().navigate(R.id.homeFragment)

                    }
                }
            }

        }?.onError {

        }?.subscribe()
    }

}