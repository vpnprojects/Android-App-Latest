package com.viewand.vpnview.ui.signup

import android.os.Bundle
import android.text.InputType
import android.util.DisplayMetrics
import android.util.Patterns
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.view.updateLayoutParams
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.view.VPNView.R
import com.view.VPNView.databinding.FragmentSignUpBinding
import com.view.VPNView.utils.SessionManager
import com.viewand.vpnview.model.WLSbRes
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class SignUpFragment : Fragment() {

    val viewModel: SignupViewModel by activityViewModels()
    private var isPasswordVisible = false
    private lateinit var binding: FragmentSignUpBinding
    @Inject
    lateinit var sessionManager: SessionManager
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ) = FragmentSignUpBinding.inflate(layoutInflater).also { binding = it }.root


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initClickListener()
        initObserver()
        viewModel.isInSignUp = true
        initView()
    }

    private fun initObserver() {
        viewModel.customerExistence.observe(viewLifecycleOwner) { res ->
            if (res.apiStatus == 1) {
                if (viewModel.isFromSignUp && viewModel.isInSignUp) {
                    Toast.makeText(requireContext(), res.error, Toast.LENGTH_SHORT).show()
                    viewModel.customerExistence.postValue(WLSbRes(apiStatus = -1))
                    binding.progressBar.visibility = View.GONE
                }
            } else {
                if (res.apiStatus != -1) {
                    viewModel.customerExistence.postValue(WLSbRes(apiStatus = -1))
                    sessionManager.setUserName(binding.emailET.text.toString())
                    findNavController().navigate(R.id.pricingFragment)
                }
            }
        }
    }

    private fun initView() {
        val displayMetrics = DisplayMetrics()
        val ratio = (376.0 / 1877.0) * 100
        val windowHeight = displayMetrics.heightPixels
      //  binding.bottomImage.updateLayoutParams { height = (windowHeight * ratio).toInt() }
    }

    private fun initClickListener() {
        binding.loginbutton.setOnClickListener {
            binding.progressBar.visibility = View.VISIBLE
            if (checkInputValidity()) {
                viewModel.tempPass = binding.passwordedit.text.toString().trim()
                viewModel.tempUserName = binding.emailET.text.toString().trim()
                viewModel.isFromSignUp = true
                viewModel.checkIfUserExists(viewModel.tempUserName)
            } else {
                binding.progressBar.visibility = View.GONE
            }
        }
        binding.passwordvisibility.setOnClickListener {
            isPasswordVisible = !isPasswordVisible
            togglePasswordVisibility()
        }
        binding.backTOLoginButton.setOnClickListener {
            findNavController().popBackStack()
            findNavController().navigate(R.id.loginFragment)
        }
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

    private fun checkInputValidity(): Boolean {
        val emailText = binding.emailET.text
        if (emailText.isEmpty()) {
            Toast.makeText(requireContext(), "Email cannot be empty", Toast.LENGTH_SHORT).show()
            return false
        }
        val isValid = Patterns.EMAIL_ADDRESS.matcher(emailText).matches()
        if (!isValid) {
            Toast.makeText(requireContext(), "Email must be valid.", Toast.LENGTH_SHORT).show()
            return false
        }
        val passText = binding.passwordedit.text
        if (passText.isEmpty()) {
            Toast.makeText(requireContext(), "Password cannot be empty", Toast.LENGTH_SHORT).show()
            return false
        }
        val passwordRegex =
            Regex("""^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[@$!%*?&])[A-Za-z\d@\$!%*?&]{8,}$""")
        val isValidPass = passwordRegex.matches(passText)
        if (!isValidPass) {
            Toast.makeText(
                requireContext(),
                "Password must be at least 8 characters with one uppercase, lowercase, number, and special character.",
                Toast.LENGTH_SHORT
            ).show()
            return false
        }
        if (binding.emailET.text.toString().trim().contains(" ")) {
            Toast.makeText(requireContext(), "Email cannot contain spaces", Toast.LENGTH_SHORT)
                .show()
            return false
        }
        return true
    }
}