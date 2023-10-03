package com.example.vpnview.Home

import androidx.lifecycle.ViewModelProvider
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.navigation.fragment.findNavController
import com.example.vpnview.R
import com.example.vpnview.databinding.FragmentHomeBinding

class HomeFragment : Fragment() {
private lateinit var binding:FragmentHomeBinding
    companion object {
        fun newInstance() = HomeFragment()
    }

    private lateinit var viewModel: HomeViewModel

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding=FragmentHomeBinding.inflate(inflater,container,false)
        return binding.root
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        viewModel = ViewModelProvider(this).get(HomeViewModel::class.java)
//incl

        // TODO: Use the ViewModel
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initClick()
        initView()
    }

    private fun initClick() {

    }

    private fun initView() {
        binding.disconnectedStateLayout.root.visibility=View.VISIBLE
        binding.disconnectedStateLayout.notification.setOnClickListener {
            findNavController().navigate(
                R.id.notificationFragment
            )
        }
    }

//    fun getVpnPopCallback(): ICallback<List<VpnPop>>? {
//        return JuiceA.vpnSdk
//            ?.fetchAllPops(SortPop(SortPopOption.COUNTRY, SortOrder.DESC))
//            ?.onNext { vpnPopsList ->
//                // Manipulate vpnPop List like set it into a Recycler View Adapter
//            }
//            ?.onError { throwable ->
//                throwable.printStackTrace()
//                // Handle any error scenario in here
//            }
//            ?.subscribe()
//    }
}