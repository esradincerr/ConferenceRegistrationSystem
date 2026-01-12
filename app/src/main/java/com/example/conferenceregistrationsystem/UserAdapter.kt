package com.example.conferenceregistrationsystem

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.example.conferenceregistrationsystem.data.User
import com.google.android.material.button.MaterialButton
import java.io.File

class UserAdapter(
    private val onDeleteClick: (User) -> Unit
) : ListAdapter<User, UserAdapter.UserVH>(DIFF) {

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<User>() {
            override fun areItemsTheSame(oldItem: User, newItem: User) = oldItem.id == newItem.id
            override fun areContentsTheSame(oldItem: User, newItem: User) = oldItem == newItem
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserVH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_user, parent, false)
        return UserVH(v)
    }

    override fun onBindViewHolder(holder: UserVH, position: Int) {
        holder.bind(getItem(position), onDeleteClick)
    }

    class UserVH(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val img = itemView.findViewById<ImageView>(R.id.imgUser)
        private val tvTitle = itemView.findViewById<TextView>(R.id.tvUserTitle)
        private val tvSub = itemView.findViewById<TextView>(R.id.tvUserSub)
        private val btnDelete = itemView.findViewById<MaterialButton>(R.id.btnDeleteUser)

        fun bind(user: User, onDeleteClick: (User) -> Unit) {
            val typeStr = when (user.type) {
                1 -> "Full Participant"
                2 -> "Student"
                else -> "None"
            }

            tvTitle.text = "${user.title} ${user.name}"
            tvSub.text = "ID: ${user.id} • Type: $typeStr"

            val path = user.photoPath
            if (!path.isNullOrBlank()) {
                val f = File(path)
                if (f.exists()) {
                    img.load(f)
                } else {
                    img.setImageResource(android.R.drawable.ic_menu_camera)
                }
            } else {
                img.setImageResource(android.R.drawable.ic_menu_camera)
            }

            btnDelete.setOnClickListener { onDeleteClick(user) }
        }
    }
}
