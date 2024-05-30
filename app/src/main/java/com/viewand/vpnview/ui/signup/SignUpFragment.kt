package com.viewand.vpnview.ui.signup

import android.os.Bundle
import android.text.InputType
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.view.VPNView.R
import com.view.VPNView.databinding.FragmentSignUpBinding
import com.viewand.vpnview.model.Metadata
import com.viewand.vpnview.model.WLDbReqBody
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class SignUpFragment : Fragment() {

    val viewModel: SignupViewModel by viewModels()
    private var isPasswordVisible = false
    private lateinit var binding: FragmentSignUpBinding

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        return FragmentSignUpBinding.inflate(layoutInflater).also { binding = it }.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initView()
        initData()
        initClickListener()
        initObserver()
    }

    private fun initObserver() {
        viewModel.signUpResponseCusDb.observe(viewLifecycleOwner) { res ->
            if (res.message.contains("success")) {
                findNavController().navigate(R.id.loginFragment)
            } else {
                if (res.message.isNotEmpty()) {
                    Toast.makeText(requireContext(), res.message, Toast.LENGTH_SHORT).show()
                }
            }
            binding.progressBar.visibility = View.GONE
        }
        viewModel.signUpResponseWlDb.observe(viewLifecycleOwner) { res ->
            if (res.custId != 1 && res.custId != -1) {
                if (res.error.isNotEmpty()) {
                    Toast.makeText(requireContext(), res.error, Toast.LENGTH_SHORT).show()
                }

            }
            binding.progressBar.visibility = View.GONE
        }
    }

    private fun initClickListener() {
        binding.loginbutton.setOnClickListener {
            binding.progressBar.visibility = View.VISIBLE
            if (checkInputValidity()) {
                viewModel.callSignUpApiWLDb(
                    WLDbReqBody(
                        acctGroupId = 2884,
                        custPassword = binding.passwordedit.text.toString().trim(),
                        custUserId = binding.emailET.text.toString().trim(),
                        metadata = Metadata(emailAddress = binding.emailET.text.toString().trim()),
                        plansInfo = null
                    )
                )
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
        if (binding.emailET.text.isEmpty()) {
            Toast.makeText(requireContext(), "Email cannot be empty", Toast.LENGTH_SHORT).show()
            return false
        }
        if (binding.passwordedit.text.isEmpty()) {
            Toast.makeText(requireContext(), "Password cannot be empty", Toast.LENGTH_SHORT).show()
            return false
        }
        return true
    }

    private fun initData() {

    }

    private fun initView() {

    }
}