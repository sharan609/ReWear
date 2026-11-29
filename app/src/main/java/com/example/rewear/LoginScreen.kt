package com.example.rewear

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.rewear.ui.theme.Cream
import com.example.rewear.ui.theme.Dark
import com.example.rewear.ui.theme.FieldBorder
import com.example.rewear.ui.theme.Forest
import com.example.rewear.ui.theme.ReWearTheme

@Composable
fun LoginScreen(
    onLogin: (String, String, Boolean) -> Unit,
    onDemoMode: () -> Unit,
    onForgotPassword: (String) -> Unit,
    onSignUp: () -> Unit,
    isLoading: Boolean = false,
    message: String? = null
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var rememberMe by remember { mutableStateOf(true) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
    ) {
        Image(
            painter = painterResource(R.drawable.black_dress),
            contentDescription = "Fashion background",
            modifier = Modifier
                .fillMaxWidth()
                .height(255.dp)
                .align(Alignment.TopCenter),
            contentScale = ContentScale.Crop
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(255.dp)
                .background(Color.Black.copy(alpha = 0.25f))
                .align(Alignment.TopCenter)
        )

        Image(
            painter = painterResource(R.drawable.denim_jacket),
            contentDescription = "Fashion background",
            modifier = Modifier
                .fillMaxWidth()
                .height(135.dp)
                .align(Alignment.BottomCenter),
            contentScale = ContentScale.Crop
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(215.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 45.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "ReWear.",
                        fontSize = 29.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    Spacer(Modifier.height(25.dp))

                    Text(
                        "Welcome back!",
                        fontSize = 17.sp,
                        color = Color.White
                    )

                    Spacer(Modifier.height(6.dp))

                    Text(
                        "Your second life in fashion starts here.",
                        fontSize = 11.sp,
                        color = Color.White
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .offset(y = (-2).dp)
                    .clip(RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp))
                    .background(Color.White)
                    .padding(horizontal = 24.dp, vertical = 32.dp)
            ) {
                Text(
                    "Login",
                    fontSize = 25.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Forest
                )

                if (message != null) {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = message,
                        fontSize = 12.sp,
                        color = Forest
                    )
                }

                Spacer(Modifier.height(22.dp))

                Text(
                    "Email Address",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Dark
                )

                Spacer(Modifier.height(8.dp))

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Enter your email here (e.g. demo@rewear.app)", fontSize = 12.sp) },
                    singleLine = true,
                    shape = RoundedCornerShape(7.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedBorderColor = FieldBorder,
                        focusedBorderColor = Forest
                    )
                )

                Spacer(Modifier.height(18.dp))

                Text(
                    "Password",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Dark
                )

                Spacer(Modifier.height(8.dp))

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Enter your password", fontSize = 12.sp) },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    shape = RoundedCornerShape(7.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedBorderColor = FieldBorder,
                        focusedBorderColor = Forest
                    )
                )

                Spacer(Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = rememberMe,
                            onCheckedChange = { rememberMe = it },
                            modifier = Modifier.size(25.dp),
                            colors = CheckboxDefaults.colors(checkedColor = Forest)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text("Remember me", fontSize = 10.sp, color = Dark)
                    }

                    Text(
                        "Forgot Password?",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Dark,
                        modifier = Modifier.clickable(enabled = !isLoading) {
                            onForgotPassword(email.trim())
                        }
                    )
                }

                Spacer(Modifier.height(20.dp))

                Button(
                    onClick = { onLogin(email.trim(), password, rememberMe) },
                    enabled = !isLoading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Forest),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text("Login", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                }

                Spacer(Modifier.height(12.dp))

                OutlinedButton(
                    onClick = onDemoMode,
                    enabled = !isLoading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(45.dp),
                    shape = RoundedCornerShape(6.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Forest)
                ) {
                    Text(
                        "Explore in Demo Mode (No Server Needed)",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                Spacer(Modifier.height(15.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Don't have an account?", fontSize = 11.sp, color = Dark)
                    TextButton(onClick = onSignUp, enabled = !isLoading) {
                        Text(
                            "Sign up",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Forest
                        )
                    }
                }
            }

            Spacer(Modifier.height(135.dp))
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun LoginScreenPreview() {
    ReWearTheme {
        LoginScreen(
            onLogin = { _, _, _ -> },
            onDemoMode = {},
            onForgotPassword = {},
            onSignUp = {}
        )
    }
}
