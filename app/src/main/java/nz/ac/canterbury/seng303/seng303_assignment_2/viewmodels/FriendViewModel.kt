package nz.ac.canterbury.seng303.seng303_assignment_2.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavController
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import nz.ac.canterbury.seng303.seng303_assignment_2.AppDatabase
import nz.ac.canterbury.seng303.seng303_assignment_2.dao.UserDao
import nz.ac.canterbury.seng303.seng303_assignment_2.models.SignInViewModel
import nz.ac.canterbury.seng303.seng303_assignment_2.models.User
import nz.ac.canterbury.seng303.seng303_assignment_2.repository.UserRepository

class FriendViewModel(private val userDao: UserDao) : ViewModel() {
    private val _searchResults = MutableStateFlow<List<User>>(emptyList())
    val searchResults: StateFlow<List<User>> = _searchResults

    fun searchUsers(query: Int, currentUserId: Int) {
        viewModelScope.launch {
            val results = userDao.searchByUserId(query)
                .filter { it.uid != currentUserId }
            _searchResults.value = results
        }
    }

    companion object {
        val CONTEXT = object : CreationExtras.Key<android.content.Context> {}

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val context = this[CONTEXT]!!
                val userDao = AppDatabase.getInstance(context).userDao()
                FriendViewModel(userDao)
            }
        }
    }
}