package com.example.geoquiz

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.geoquiz.ui.theme.GeoQuizTheme

data class Question( //класс для хранения данных
    val text: String,
    val answer: Boolean
)

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GeoQuizTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = Color.White,
                    topBar = {
                        TopAppBar(
                            title = {
                                Text(text = "GeoQuiz")
                            },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = Color(0xFF6200EE),
                                titleContentColor = Color.White
                            )
                        )
                    }
                ) { innerPadding ->
                    Greeting(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun Greeting(modifier: Modifier = Modifier) {
    val questions = listOf(
        Question("Canberra is the capital of Australia.", true),
        Question("The Pacific Ocean is larger than the Atlantic Ocean.", true),
        Question("The Suez Canal connects the Red Sea and the Indian Ocean.", false),
        Question("The source of the Nile River is in Egypt.", false),
        Question("The Amazon River is the longest river in the Americas.", true),
        Question("Lake Baikal is the world's oldest and deepest freshwater lake.", true)
    )
    var currentIndex by remember { mutableIntStateOf(0) } //индекс текущего вопроса
    var isAnswered by remember { mutableStateOf(false) } //переменная, ответил ли юзер на текущ. вопрос
    var correctAnswers by remember { mutableIntStateOf(0) } //кол-во правильных ответов
    var showResult by remember { mutableStateOf(false) } //нужно ли шоу окно результатов
    val currentQuestion =
        questions[currentIndex] //переменная, хранит текст текущего вопроса и ответ
    val isQuizFinished = //тру, иф юзер на ласт вопросе и уже ответил на него
        currentIndex == questions.lastIndex && isAnswered
    val context = LocalContext.current //всплывающие сообщения андроид

    fun checkAnswer(userAnswer: Boolean) {
        if (isAnswered) return
        val message = if (userAnswer == currentQuestion.answer) {
            correctAnswers++ //подсчет правильных ответов
            "Correct!"
        } else {
            "Incorrect!"
        }
        isAnswered = true
        if (currentIndex == questions.lastIndex) {
            showResult = true //иф ответ на ласт вопрос, отображение финального окна
        } else {
            Toast.makeText(
                context,
                message,
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        Text(
            text = currentQuestion.text,
            fontSize = 16.sp,
            color = Color(0xFF757575),
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(16.dp))

        if (!isAnswered) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                //!!!!!!кнопки
                Button(
                    onClick = {
                        checkAnswer(true)
                    },
                    shape = RoundedCornerShape(4.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF6200EE),
                        contentColor = Color.White
                    )
                ) {
                    Text(text = "TRUE")
                }
                Button(
                    onClick = {
                        checkAnswer(false)
                    },
                    shape = RoundedCornerShape(4.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF6200EE),
                        contentColor = Color.White
                    )
                ) {
                    Text(text = "FALSE")
                }
            }
        } else {
            Spacer(modifier = Modifier.height(48.dp))
        }
//!!!!!кнопка дальше, +1 к индексу вопроса
        Spacer(modifier = Modifier.height(16.dp))
        if (!isQuizFinished) { //скрыть кнопку афтер завершения теста
            Button(
                onClick = {
                    if (isAnswered && currentIndex < questions.lastIndex) {
                        currentIndex++ //следующий вопрос
                        isAnswered = false //вернуть кнопки для ответа на нью вопрос
                    }
                },
                enabled = isAnswered && currentIndex < questions.lastIndex, //доступность кнопки
                modifier = Modifier.align(Alignment.End),
                shape = RoundedCornerShape(4.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF6200EE),
                    contentColor = Color.White
                )
            ) {
                Text(text = "NEXT")

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = "❯",
                    fontSize = 18.sp,
                    color = Color(0xFFBDBDBD)
                )
            }
        }
    }
    if (showResult) { //!!!!результаты
        AlertDialog(
            onDismissRequest = {
                showResult = false
            },
            title = {
                Text(text = "Quiz completed!")
            },
            text = {
                Text(
                    text = "Correct answers: $correctAnswers out of ${questions.size}"
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResult = false
                    }
                ) {
                    Text(
                        text = "OK",
                        color = Color(0xFF6200EE)
                    )
                }
            },
            containerColor = Color.White,
            titleContentColor = Color.Black,
            textContentColor = Color.Black
        )
    }
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    GeoQuizTheme {
        Greeting()
    }
}