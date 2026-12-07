package com.example.turniejmobilny.ui.tournaments

import com.example.turniejmobilny.databinding.ItemTournamentBinding
import com.example.turniejmobilny.data.model.Tournament
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView

class TournamentAdapter(
    private var items: List<Tournament> = emptyList(),
    private val onItemClick: (Tournament) -> Unit = {},
    private val onEditClick: (Tournament) -> Unit = {},
    private val onDeleteClick: (Tournament) -> Unit = {}
) : RecyclerView.Adapter<TournamentAdapter.TournamentViewHolder>() {

    inner class TournamentViewHolder(
        private val binding: ItemTournamentBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(tournament: Tournament) {
            binding.tvTournamentName.text = tournament.name
            binding.tvTournamentSport.text = tournament.sportType
            binding.tvTournamentDate.text = tournament.date
            binding.tvTournamentStatus.text = tournament.status

            binding.root.setOnClickListener { onItemClick(tournament) }
            binding.btnEditTournament.setOnClickListener { onEditClick(tournament) }
            binding.btnDeleteTournament.setOnClickListener { onDeleteClick(tournament) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TournamentViewHolder {
        val binding = ItemTournamentBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return TournamentViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TournamentViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    fun submitList(newItems: List<Tournament>) {
        items = newItems
        notifyDataSetChanged()
    }
}