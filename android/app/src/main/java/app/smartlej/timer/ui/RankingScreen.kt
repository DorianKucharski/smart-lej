package app.smartlej.timer.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.smartlej.timer.R
import app.smartlej.timer.domain.RankingRow
import app.smartlej.timer.domain.SMALLEST_RANKED_VOLUME_ML
import app.smartlej.timer.domain.secondsTextOf

@Composable
fun RankingScreen(ranking: List<RankingRow>) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text(
                stringResource(R.string.ranking_rule, SMALLEST_RANKED_VOLUME_ML),
                modifier = Modifier.padding(top = 16.dp),
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        if (ranking.isEmpty()) {
            item { Text(stringResource(R.string.ranking_is_empty)) }
        }
        itemsIndexed(ranking, key = { _, row -> row.playerName }) { index, row ->
            RankingRowLine(place = index + 1, row = row)
        }
    }
}

@Composable
private fun RankingRowLine(place: Int, row: RankingRow) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(place.toString(), style = MaterialTheme.typography.headlineMedium)
            Column {
                Text(row.playerName, style = MaterialTheme.typography.titleMedium)
                Text(
                    stringResource(R.string.millilitres, row.bestRunVolumeMl) + "  " +
                        pluralStringResource(R.plurals.ranked_runs, row.rankedRunCount, row.rankedRunCount),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
        Text(stringResource(R.string.seconds, secondsTextOf(row.bestDurationMs)), style = MaterialTheme.typography.headlineMedium)
    }
}
