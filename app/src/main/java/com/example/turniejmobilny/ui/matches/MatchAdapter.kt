package com.example.turniejmobilny.ui.matches


import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.turniejmobilny.R
import com.example.turniejmobilny.data.model.Match
import com.example.turniejmobilny.databinding.ItemMatchBinding

class MatchAdapter(
    private var items: List<Match> = emptyList(),
    private var teamNames: Map<Long, String> = emptyMap(),
    private val onMatchClick: (Match) -> Unit = {},
    private val onDeleteClick: (Match) -> Unit = {}
) : RecyclerView.Adapter<MatchAdapter.MatchViewHolder>() {

    inner class MatchViewHolder(
        private val binding: ItemMatchBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(match: Match) {
            val homeName = teamNames[match.homeTeamId] ?: "Drużyna #${match.homeTeamId}"
            val awayName = teamNames[match.awayTeamId] ?: "Drużyna #${match.awayTeamId}"

            binding.tvMatchTeams.text = "$homeName vs $awayName"
            binding.tvMatchDateTimePitch.text = "${match.matchDateTime} • ${match.pitch}"

            val context = binding.root.context
            binding.tvMatchScoreStatus.text = if (
                match.status == Match.STATUS_PLAYED &&
                match.homeScore != null &&
                match.awayScore != null
            ) {
                "${context.getString(R.string.match_status_played)}: ${match.homeScore} : ${match.awayScore}"
            } else {
                context.getString(R.string.match_status_scheduled)
            }

            binding.root.setOnClickListener { onMatchClick(match) }
            binding.btnDeleteMatch.setOnClickListener { onDeleteClick(match) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MatchViewHolder {
        val binding = ItemMatchBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return MatchViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MatchViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    fun submitList(newItems: List<Match>, newTeamNames: Map<Long, String>) {
        items = newItems
        teamNames = newTeamNames
        notifyDataSetChanged()
    }
}