package com.example.thenewsapp.ui.theme

import android.app.Application
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.thenewsapp.models.Article
import com.example.thenewsapp.models.NewsResponse
import com.example.thenewsapp.repository.NewsRepository
import com.example.thenewsapp.util.Resource
import kotlinx.coroutines.launch
import okio.IOException
import retrofit2.Response
import retrofit2.http.Query
import java.lang.Boolean.TRUE
import java.util.Locale.IsoCountryCode

class NewsViewModel(app : Application , val newsRepository: NewsRepository) : AndroidViewModel(app) {


    val headlines : MutableLiveData<Resource<NewsResponse>> = MutableLiveData()
    var headlinesPage = 1
    var headlinesResponse: NewsResponse? = null

    val searchNews : MutableLiveData<Resource<NewsResponse>> = MutableLiveData()
    var searchNewsPage = 1
    var searchNewsResponse : NewsResponse? = null
    var newSearchQuery : String? = null
    var oldSearchQuery : String? = null


    private fun handleHeadlinesResponse(response: Response<NewsResponse>): Resource<NewsResponse>{
      if(response.isSuccessful){
          response.body()?.let { resultResponse ->
              headlinesPage++
              if(headlinesResponse == null){
                 headlinesResponse == resultResponse
              }
              else{
                  val oldArticles = headlinesResponse?.articles
                  val newArticles = resultResponse.articles
                  oldArticles?.addAll(newArticles)
              }
              return Resource.Success( headlinesResponse?: resultResponse)
          }
      }

        return  Resource.Errors(response.message())
    }


    fun addToFavourites(article : Article) = viewModelScope.launch {
        newsRepository.upsert(article)
    }

    fun getFavouriteNews() =newsRepository.getFavouriteNews()


    fun deleteArticle(article : Article) = viewModelScope.launch {
        newsRepository.deleteArticle(article)
    }

    fun internetConnection(context : Context) : Boolean{
        (context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager).apply {
           return getNetworkCapabilities(activeNetwork)?.run {
               when {
                   hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> TRUE
                   hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> TRUE
                   hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> TRUE
                   else -> false

               }
           } ?: false
        }

    }



    private suspend fun headlinesInternet(countryCode: String){
        headlines.postValue(Resource.Loading())

        try {
            if(internetConnection((this.getApplication()))){
                val response = newsRepository.getHeadlines(countryCode , headlinesPage)
                headlines.postValue(handleHeadlinesResponse(response))

            }
            else{
                headlines.postValue(Resource.Errors("No internet"))
            }
        } catch (t :Throwable){

            when(t){
                is IOException -> headlines.postValue(Resource.Errors("Unable to connect"))
                else -> headlines.postValue(Resource.Errors("No signal"))
            }

        }

    }


    private suspend fun searchNewsInternet( searchQuery: String) {
        newSearchQuery = searchQuery
        searchNews.postValue(Resource.Loading())

        try {
            if (internetConnection(this.getApplication())) {
                val response = newsRepository.searchNews(searchQuery, searchNewsPage)
                searchNews.postValue(handleSearchNewsResponse(response))
            } else {
                searchNews.postValue(Resource.Errors("no internet "))
            }
        } catch (t: Throwable) {

            when (t) {
                is IOException -> headlines.postValue(Resource.Errors("Unable to connect"))
                else -> headlines.postValue(Resource.Errors("No signal"))
            }
        }

    }



    fun getHeadlines(countryCode: String) = viewModelScope.launch{
headlinesInternet(countryCode)
    }


    fun searchNews(searchQuery: String) = viewModelScope.launch {
        searchNewsInternet(searchQuery)
    }

    init {
        getHeadlines("us")
    }


    private fun handleSearchNewsResponse(response: Response<NewsResponse>): Resource<NewsResponse> {
        if (response.isSuccessful) {
            response.body()?.let { resultResponse ->
                if (searchNewsResponse == null || newSearchQuery != oldSearchQuery) {
                    searchNewsPage = 1
                    oldSearchQuery = newSearchQuery
                    searchNewsResponse = resultResponse
                } else {
                    searchNewsPage++
                    val oldArticles = searchNewsResponse?.articles
                    val newArticles = resultResponse.articles
                    oldArticles?.addAll(newArticles)
                }
                return Resource.Success(searchNewsResponse ?: resultResponse)
            }
        }
        return Resource.Errors(response.message())
    }


}