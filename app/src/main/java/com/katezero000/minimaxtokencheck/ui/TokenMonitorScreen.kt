package com.katezero000.minimaxtokencheck.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.katezero000.minimaxtokencheck.data.UsageSnapshot
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TokenMonitorScreen(viewModel: TokenMonitorViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Surface(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF121212), Color(0xFF1E3A5F), Color(0xFF0A7FA2))
                    )
                )
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Minimax Token Plan 监测",
                    color = Color.White,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )

                OutlinedTextField(
                    value = state.apiKey,
                    onValueChange = viewModel::updateApiKey,
                    label = { Text("密钥") },
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = state.refreshMinutes,
                    onValueChange = viewModel::updateRefreshMinutes,
                    label = { Text("定时刷新(分钟)") },
                    modifier = Modifier.fillMaxWidth()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = viewModel::startMonitoring) {
                        Text("开始定时监测")
                    }
                    Button(onClick = viewModel::stopMonitoring) {
                        Text("停止")
                    }
                    Button(onClick = viewModel::refreshNow) {
                        Text("立即刷新")
                    }
                }

                if (state.isRefreshing) {
                    CircularProgressIndicator()
                }

                state.error?.let {
                    Text(text = it, color = Color(0xFFFFB4AB))
                }

                AnimatedVisibility(
                    visible = state.latest != null,
                    enter = fadeIn() + expandVertically()
                ) {
                    state.latest?.let {
                        UsageCards(snapshot = it)
                    }
                }

                OutlinedTextField(
                    value = state.historyQuery,
                    onValueChange = viewModel::updateHistoryQuery,
                    label = { Text("历史查询(输入日期片段，例如 2026-06-16)") },
                    modifier = Modifier.fillMaxWidth()
                )

                Text("历史结果", color = Color.White, style = MaterialTheme.typography.titleMedium)
                HistoryList(state.filteredHistory)
            }
        }
    }
}

@Composable
private fun UsageCards(snapshot: UsageSnapshot) {
    val fiveHourProgress by animateFloatAsState(
        targetValue = (snapshot.tokensInFiveHours / 200_000f).coerceIn(0f, 1f),
        label = "fiveHourProgress"
    )
    val weekProgress by animateFloatAsState(
        targetValue = (snapshot.tokensInWeek / 1_000_000f).coerceIn(0f, 1f),
        label = "weekProgress"
    )

    Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("五小时用量: ${snapshot.tokensInFiveHours}", style = MaterialTheme.typography.titleMedium)
            LinearProgressIndicator(progress = { fiveHourProgress }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            Text("周用量: ${snapshot.tokensInWeek}", style = MaterialTheme.typography.titleMedium)
            LinearProgressIndicator(progress = { weekProgress }, modifier = Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun HistoryList(history: List<UsageSnapshot>) {
    if (history.isEmpty()) {
        Text("暂无历史记录", color = Color.White)
        return
    }

    val formatter = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
    LazyColumn(
        modifier = Modifier
            .height(320.dp)
            .fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(history, key = { it.id }) { item ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(formatter.format(Date(item.createdAtMillis)), style = MaterialTheme.typography.labelLarge)
                    Text("5小时: ${item.tokensInFiveHours}")
                    Text("周: ${item.tokensInWeek}")
                }
            }
        }
    }
}
