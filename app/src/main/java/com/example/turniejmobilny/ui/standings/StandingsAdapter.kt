package com.example.turniejmobilny.ui.standings

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.turniejmobilny.databinding.ItemStandingsRowBinding
import com.example.turniejmobilny.domain.StandingRow

class StandingsAdapter (
    private var items: List<StandingRow> = emptyList()
) : RecyclerView.Adapter<StandingsAdapter.StandingsViewHolder>(){

    inner class StandingsViewHolder(
        private val binding: ItemStandingsRowBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(row: StandingRow) {
            binding.tvPos.text = row.position.toString()
            binding.tvTeamName.text = row.teamName
            binding.tvPlayed.text = row.played.toString()
            binding.tvWins.text = row.wins.toString()
            binding.tvDraws.text = row.draws.toString()
            binding.tvLosses.text = row.losses.toString()
            binding.tvGoals.text = "${row.goalsFor}:${row.goalsAgainst}"
            binding.tvGoalDiff.text = if (row.goalDifference > 0) {
                "+${row.goalDifference}"
            } else {
                row.goalDifference.toString()
            }
            binding.tvPoints.text = row.points.toString()
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): StandingsViewHolder {
        val binding = ItemStandingsRowBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return StandingsViewHolder(binding)
    }

    override fun onBindViewHolder(holder: StandingsViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    fun submitList(newItems: List<StandingRow>){
        items = newItems
        notifyDataSetChanged()
    }
}