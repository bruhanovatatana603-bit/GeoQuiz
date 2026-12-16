
package com.example.geoquiz

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

data class Question(
    val text: String,
    val answer: Boolean
)

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            GeoQuizApp()
        }
    }
}

@Composable
fun GeoQuizApp() {

    val questions = listOf(
        Question("Canberra is the capital of Australia.", true),
        Question("The Pacific Ocean is larger than the Atlantic Ocean.", true),
        Question("The Suez Canal connects the Red Sea and the Indian Ocean.", false),
        Question("The source of the Nile River is in Egypt.", false),
        Question("The Amazon River is the longest river in the Americas.", true),
        Question("Lake Baikal is the world's oldest and deepest freshwater lake.", true)
    )

    var currentQuestion by remember { mutableIntStateOf(0) }
    var correctAnswers by remember { mutableIntStateOf(0) }
    var isAnswered by remember { mutableStateOf(false) }
    var quizFinished by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    val question = questions[currentQuestion]
    val isLastQuestion = currentQuestion == questions.lastIndex

    fun checkAnswer(userAnswer: Boolean) {
        if (!isAnswered) {
            isAnswered = true

            if (userAnswer == question.answer) {
                correctAnswers++
            }

            if (isLastQuestion) {
                quizFinished = true

                coroutineScope.launch {
                    snackbarHostState.showSnackbar(
                        message = "Тест завершён! Правильных ответов: $correctAnswers из ${questions.size}"
                    )
                }
            }
        }
    }

    MaterialTheme {

        Scaffold(
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState)
            }
        ) { paddingValues ->

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {

                Text(
                    text = "GeoQuiz",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Вопрос ${currentQuestion + 1} из ${questions.size}",
                    fontSize = 18.sp
                )

                Spacer(modifier = Modifier.height(32.dp))

                Text(
                    text = question.text,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Medium
                )

                Spacer(modifier = Modifier.height(32.dp))

                if (!isAnswered) {

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {

                        Button(
                            onClick = {
                                checkAnswer(true)
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("True")
                        }

                        Button(
                            onClick = {
                                checkAnswer(false)
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("False")
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                if (isAnswered && !isLastQuestion) {

                    Button(
                        onClick = {
                            currentQuestion++
                            isAnswered = false
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Next")
                    }
                }

                if (quizFinished) {

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Тест завершён!",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "Ваш результат: $correctAnswers из ${questions.size}",
                        fontSize = 18.sp
                    )
                }
            }
        }
    }
}
