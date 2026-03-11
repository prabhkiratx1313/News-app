//package com.example.thenewsapp.ui.theme.fragments
//
//import android.content.Context
//import android.os.Bundle
//import androidx.fragment.app.Fragment
//import android.view.LayoutInflater
//import android.view.View
//import android.view.ViewGroup
//import androidx.lifecycle.Observer
//import androidx.navigation.fragment.findNavController
//import androidx.recyclerview.widget.ItemTouchHelper
//import androidx.recyclerview.widget.LinearLayoutManager
//import androidx.recyclerview.widget.RecyclerView
//import com.example.thenewsapp.R
//import com.example.thenewsapp.adapters.NewsAdapter
//import com.example.thenewsapp.databinding.FragmentFavouritesBinding
//import com.example.thenewsapp.ui.theme.MainActivity
//import com.example.thenewsapp.ui.theme.NewsViewModel
//import com.google.android.material.snackbar.Snackbar
//
//
//class FavouritesFragment : Fragment(R.layout.fragment_favourites) {
//  lateinit var  newsViewModel : NewsViewModel
//  lateinit var  newsAdapter: NewsAdapter
//  lateinit var binding : FragmentFavouritesBinding
//
//
//    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
//        super.onViewCreated(view, savedInstanceState)
//        binding = FragmentFavouritesBinding.bind(view)
//
//        newsViewModel = (activity as MainActivity).newsViewModel
//        setupFavouritesRecycler()
//
//        newsAdapter.setOnItemClickListener{
//            val bundle = Bundle().apply {
//                putSerializable("article" , it)
//            }
//            findNavController().navigate(R.id.action_favouritesFragment2_to_articleFragment , bundle)
//
//        }
//
//        val itemTouchHelperCallback = object : ItemTouchHelper.SimpleCallback( ItemTouchHelper.UP or ItemTouchHelper.DOWN or ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT){
//            override fun onMove(
//                recyclerView: RecyclerView,
//                viewHolder: RecyclerView.ViewHolder,
//                target: RecyclerView.ViewHolder
//            ): Boolean {
//                return true
//            }
//
//            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
//                val position = viewHolder.adapterPosition
//                val article = newsAdapter.differ.currentList[position]
//                newsViewModel.deleteArticle(article)
//                Snackbar.make(view , " Removed from favourites " , Snackbar.LENGTH_LONG).apply {
//                    setAction("undo"){
//                        newsViewModel.addToFavourites(article)
//                    }
//                    show()
//                }
//            }
//
//        }
//
//        ItemTouchHelper(itemTouchHelperCallback).apply {
//            attachToRecyclerView(binding.recyclerFavourites)
//        }
//
//
//        newsViewModel.getFavouriteNews().observe( viewLifecycleOwner , Observer { articles ->
//            newsAdapter.differ.submitList(articles)
//        } )
//
//
//
//
//
//    }
//
//    private fun  setupFavouritesRecycler(){
//        newsAdapter = NewsAdapter()
//        binding.recyclerFavourites.apply {
//            adapter = newsAdapter
//            layoutManager = LinearLayoutManager(activity)
//        }
//    }
//
//
//
//}
package com.example.thenewsapp.ui.theme.fragments

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.View
import androidx.lifecycle.Observer
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.thenewsapp.R
import com.example.thenewsapp.adapters.NewsAdapter
import com.example.thenewsapp.databinding.FragmentFavouritesBinding
import com.example.thenewsapp.models.Article
import com.example.thenewsapp.ui.theme.MainActivity
import com.google.android.material.snackbar.Snackbar

class FavouritesFragment : Fragment(R.layout.fragment_favourites) {

    lateinit var newsViewModel: com.example.thenewsapp.ui.theme.NewsViewModel
    lateinit var newsAdapter: NewsAdapter
    lateinit var binding: FragmentFavouritesBinding

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding = FragmentFavouritesBinding.bind(view)

        newsViewModel = (activity as MainActivity).newsViewModel
        setupFavouritesRecycler()

        newsAdapter.setOnItemClickListener { article ->  // ← explicit parameter name
            val bundle = Bundle().apply {
                putSerializable("article", article)
            }
            findNavController().navigate(R.id.action_favouritesFragment2_to_articleFragment, bundle)
        }

        val itemTouchHelperCallback = object : ItemTouchHelper.SimpleCallback(
            ItemTouchHelper.UP or ItemTouchHelper.DOWN,  // dragDirs
            ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT // swipeDirs ← separated into second parameter
        )

        {
            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean {
                return true
            }

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.adapterPosition
                val article = newsAdapter.differ.currentList[position]
                newsViewModel.deleteArticle(article)
                Snackbar.make(view, "Removed from favourites", Snackbar.LENGTH_LONG).apply {
                    setAction("Undo") {
                        newsViewModel.addToFavourites(article)
                    }
                    show()
                }
            }
        }

        ItemTouchHelper(itemTouchHelperCallback).apply {
            attachToRecyclerView(binding.recyclerFavourites)
        }

        newsViewModel.getFavouriteNews().observe(viewLifecycleOwner, Observer { articles ->
            newsAdapter.differ.submitList(articles)
        })
    }

    private fun setupFavouritesRecycler() {
        newsAdapter = NewsAdapter()
        binding.recyclerFavourites.apply {
            adapter = newsAdapter
            layoutManager = LinearLayoutManager(activity)
        }
    }
}