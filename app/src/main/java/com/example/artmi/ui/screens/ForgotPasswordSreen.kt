package com.example.artmi.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.rememberNavController
import com.example.artmi.ui.theme.ArtmiTheme



@Composable
fun ForgotPasswordScreen(navController: NavController) {
    // data state def.
    var email by remember { mutableStateOf("") }
    // this will reference whether a reset password email
    //has been sent to the user or not
    var sent by remember { mutableStateOf(false) }
    Box(modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center){
        Column(modifier = Modifier.fillMaxWidth()
            .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally){
            IconButton(onClick = {navController.popBackStack()},
                modifier = Modifier.align(Alignment.Start)) {
                Icon(Icons.Default.ArrowBack,
                    "back",
                    tint = MaterialTheme.colorScheme.onBackground)}

                Spacer(Modifier.height(24.dp))
                Text("Enter your email and we will set you a reset link",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                Spacer(Modifier.height(32.dp))
                // if email has been sent show message else show form
                if (sent){
                    Text("Reset link has already be sent. Kindly check your inbox!!",
                        color = MaterialTheme.colorScheme.onPrimaryContainer)
                } else {
                    Spacer(Modifier.height(16.dp))
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email") },
                        leadingIcon = {Icon  (Icons.Default.Email,
                            contentDescription = null)},
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email
                        )

                    )
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = { sent = true },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(12.dp),
                        enabled = email.isNotBlank()
                    ) {
                        Text("Send Reset Link")
                    }
                }
            }
        }
    }
@Preview(showBackground = true)
@Composable
fun ForgotPasswordPreview(){
    ArtmiTheme {
        ForgotPasswordScreen(navController = rememberNavController())
    }
}
