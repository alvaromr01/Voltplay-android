package com.example.voltplay.ui.live

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.voltplay.R
import com.example.voltplay.data.model.LiveChannel
import com.example.voltplay.databinding.ItemLiveChannelBinding

class LiveTvAdapter(
    private val channels: List<LiveChannel>,
    private val onClick: (LiveChannel) -> Unit
) : RecyclerView.Adapter<LiveTvAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemLiveChannelBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemLiveChannelBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val channel = channels[position]
        holder.binding.tvChannelName.text = channel.name

        Glide.with(holder.itemView)
            .load(channel.stream_icon)
            .placeholder(R.drawable.default_channel_icon)
            .error(R.drawable.default_channel_icon)
            .into(holder.binding.ivChannelLogo)

        holder.itemView.setOnClickListener {
            onClick(channel)
        }
    }

    override fun getItemCount() = channels.size
}
