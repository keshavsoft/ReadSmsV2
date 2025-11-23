package com.example.readsmsv2.ui.transform

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.readsmsv2.databinding.FragmentTransformBinding
import com.example.readsmsv2.databinding.ItemTransformBinding
import android.net.Uri
import android.widget.Toast

class TransformFragment : Fragment() {

    private var _binding: FragmentTransformBinding? = null
    private val binding get() = _binding!!

    companion object {
        private const val PERMISSION_REQUEST_CODE = 100
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTransformBinding.inflate(inflater, container, false)
        val root: View = binding.root

        val recyclerView = binding.recyclerviewTransform
        val smsAdapter = SmsAdapter()
        recyclerView.adapter = smsAdapter

        if (ContextCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.READ_SMS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                requireActivity(),
                arrayOf(Manifest.permission.READ_SMS),
                PERMISSION_REQUEST_CODE
            )
        } else {
            loadSms(smsAdapter)
        }

        return root
    }

    private fun loadSms(adapter: SmsAdapter) {
        val smsMessages = getSmsMessages()
        if (smsMessages.isEmpty()) {
            Toast.makeText(requireContext(), "No SMS found", Toast.LENGTH_SHORT).show()
        }
        adapter.submitList(smsMessages)
    }

    private fun getSmsMessages(): List<String> {
        val smsList = mutableListOf<String>()
        val cursor = requireContext().contentResolver.query(
            Uri.parse("content://sms/inbox"),
            arrayOf("address", "body", "date"),
            null,
            null,
            "date DESC"
        )
        cursor?.use {
            while (it.moveToNext()) {
                val address = it.getString(it.getColumnIndexOrThrow("address"))
                val body = it.getString(it.getColumnIndexOrThrow("body"))
                smsList.add("$address: $body")
            }
        }
        return smsList
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                val recyclerView = binding.recyclerviewTransform
                val smsAdapter = SmsAdapter()
                recyclerView.adapter = smsAdapter
                loadSms(smsAdapter)
            } else {
                Toast.makeText(requireContext(), "Permission denied", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    // Adapter class for displaying SMS messages
    class SmsAdapter :
        ListAdapter<String, SmsViewHolder>(object : DiffUtil.ItemCallback<String>() {
            override fun areItemsTheSame(oldItem: String, newItem: String) = oldItem == newItem
            override fun areContentsTheSame(oldItem: String, newItem: String) = oldItem == newItem
        }) {

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SmsViewHolder {
            val binding = ItemTransformBinding.inflate(LayoutInflater.from(parent.context))
            return SmsViewHolder(binding)
        }

        override fun onBindViewHolder(holder: SmsViewHolder, position: Int) {
            holder.textView.text = getItem(position)
            holder.imageView.visibility = View.GONE // Hide the old avatar
        }
    }

    class SmsViewHolder(binding: ItemTransformBinding) :
        RecyclerView.ViewHolder(binding.root) {
        val imageView: ImageView = binding.imageViewItemTransform
        val textView: TextView = binding.textViewItemTransform
    }
}
