package app.smartlej.timer.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.smartlej.timer.R

@Composable
fun AboutScreen() {
    val browser = LocalUriHandler.current
    val buildGuideAddress = stringResource(R.string.build_guide_address)
    val repositoryAddress = stringResource(R.string.repository_address)

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(stringResource(R.string.about_explanation))
        Button(onClick = { browser.openUri(buildGuideAddress) }, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.open_build_guide))
        }
        OutlinedButton(onClick = { browser.openUri(repositoryAddress) }, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.open_repository))
        }
    }
}
