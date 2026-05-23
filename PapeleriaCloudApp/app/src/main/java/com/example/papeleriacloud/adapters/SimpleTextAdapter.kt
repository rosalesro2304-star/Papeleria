package com.example.papeleriacloud.adapters

import android.view.*
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class SimpleTextAdapter(private val rows: MutableList<String>, private val onClick:(String)->Unit = {}) : RecyclerView.Adapter<SimpleTextAdapter.VH>() {
    class VH(v: TextView): RecyclerView.ViewHolder(v){ val txt=v }
    override fun onCreateViewHolder(p: ViewGroup, v: Int): VH { val t=TextView(p.context); t.setPadding(24,20,24,20); t.textSize=16f; return VH(t) }
    override fun getItemCount()=rows.size
    override fun onBindViewHolder(h: VH, pos:Int){ h.txt.text=rows[pos]; h.txt.setOnClickListener{onClick(rows[pos])} }
    fun update(x: List<String>){ rows.clear(); rows.addAll(x); notifyDataSetChanged() }
}
