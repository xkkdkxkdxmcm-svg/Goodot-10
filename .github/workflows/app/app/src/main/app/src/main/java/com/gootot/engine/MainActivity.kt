
package com.gootot.engine

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.sceneview.SceneView
import io.github.sceneview.rememberModelInstance

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = android.graphics.Color.rgb(12, 15, 23)
        window.navigationBarColor = android.graphics.Color.rgb(12, 15, 23)

        setContent {
            GoototEngine()
        }
    }
}

private val DarkBackground = Color(0xFF0B1019)
private val PanelColor = Color(0xFF151E2B)
private val AccentColor = Color(0xFF00C8FF)

@Composable
fun GoototEngine() {

    var selectedModel by remember {
        mutableStateOf<Uri?>(null)
    }

    var modelName by remember {
        mutableStateOf("Model yok")
    }

    var status by remember {
        mutableStateOf("Motor hazır")
    }

    val modelPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->

        if (uri != null) {

            try {
                modelName = uri.lastPathSegment
                    ?.substringAfterLast("/")
                    ?: "3D Model"

                selectedModel = uri
                status = "Model yükleniyor"

            } catch (e: Exception) {

                status = "Dosya açılamadı: ${e.message}"
            }
        }
    }

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = AccentColor,
            background = DarkBackground,
            surface = PanelColor
        )
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(DarkBackground)
        ) {

            // HEADER

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(55.dp)
                    .background(PanelColor)
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    text = "GOOTOT",
                    color = AccentColor,
                    fontSize = 23.sp,
                    fontWeight = FontWeight.ExtraBold
                )

                Spacer(Modifier.width(7.dp))

                Text(
                    text = "10 3D ENGINE",
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.weight(1f))

                Text(
                    text = "V1.0",
                    color = Color.LightGray,
                    fontSize = 12.sp
                )
            }

            // TOOLBAR

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF101722))
                    .padding(8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                Button(
                    onClick = {
                        modelPicker.launch(
                            arrayOf(
                                "model/gltf-binary",
                                "model/gltf+json",
                                "*/*"
                            )
                        )
                    },
                    shape = RoundedCornerShape(8.dp)
                ) {

                    Text("MODEL AÇ")
                }

                OutlinedButton(
                    onClick = {
                        selectedModel = null
                        modelName = "Model yok"
                        status = "Sahne temizlendi"
                    },
                    shape = RoundedCornerShape(8.dp)
                ) {

                    Text("SAHNEYİ TEMİZLE")
                }
            }

            // VIEWPORT

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(5.dp)
                    .background(
                        Color(0xFF080D14),
                        RoundedCornerShape(10.dp)
                    )
            ) {

                SceneView(
                    modifier = Modifier.fillMaxSize()
                ) {

                    selectedModel?.let { uri ->

                        rememberModelInstance(
                            modelLoader,
                            uri.toString()
                        )?.let { instance ->

                            ModelNode(
                                modelInstance = instance,
                                scaleToUnits = 2.0f,
                                autoAnimate = true
                            )
                        }
                    }
                }

                if (selectedModel == null) {

                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {

                        Text(
                            text = "GOOTOT 10",
                            color = AccentColor,
                            fontSize = 30.sp,
                            fontWeight = FontWeight.ExtraBold
                        )

                        Spacer(Modifier.height(8.dp))

                        Text(
                            text = "3D DEVELOPMENT ENVIRONMENT",
                            color = Color.White,
                            fontSize = 11.sp
                        )

                        Spacer(Modifier.height(12.dp))

                        Text(
                            text = "Başlamak için MODEL AÇ düğmesine bas.",
                            color = Color.Gray,
                            fontSize = 11.sp
                        )
                    }
                }
            }

            // INSPECTOR / STATUS PANEL

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PanelColor)
                    .padding(12.dp)
            ) {

                Text(
                    text = "PROJECT INSPECTOR",
                    color = AccentColor,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(7.dp))

                Text(
                    text = "MODEL: $modelName",
                    color = Color.White,
                    fontSize = 11.sp
                )

                Spacer(Modifier.height(4.dp))

                Text(
                    text = "DURUM: $status",
                    color = Color.LightGray,
                    fontSize = 11.sp
                )

                Spacer(Modifier.height(4.dp))

                Text(
                    text = "FORMAT: GLB / glTF",
                    color = AccentColor,
                    fontSize = 10.sp
                )

                Text(
                    text = "KAMERA: Dokunmatik yörünge kontrolü",
                    color = Color.Gray,
                    fontSize = 10.sp
                )
            }
        }
    }
}
