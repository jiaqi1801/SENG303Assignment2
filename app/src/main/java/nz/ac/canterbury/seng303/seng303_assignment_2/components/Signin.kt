package nz.ac.canterbury.seng303.seng303_assignment_2.view

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.MutableCreationExtras
import androidx.lifecycle.viewmodel.compose.viewModel
import nz.ac.canterbury.seng303.seng303_assignment_2.models.SignInViewModel
import nz.ac.canterbury.seng303.seng303_assignment_2.repository.UserRepository
import java.security.SecureRandom




@Composable
fun SignInComponent(userRepository: UserRepository) {


    return Column () {
        TextField(viewModel.userName,
                    onValueChange = {viewModel.updateUserName(it)})
        TextField(viewModel.userName,
            onValueChange = {viewModel.updateUserName(it)})
    }
}