package app.stride

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

@Composable fun HealthAccessChoices(
    supportedPermissions: Set<String>,
    granted: Set<String>,
    selected: Set<String>,
    busy: Boolean,
    onSelected: (Set<String>) -> Unit,
) {
    var expanded by remember { mutableStateOf<String?>(null) }
    Text("All your health categories", style = MaterialTheme.typography.titleLarge)
    Text("${granted.intersect(supportedPermissions).size} of ${supportedPermissions.size} supported permissions allowed", style = MaterialTheme.typography.bodySmall)
    OutlinedButton(onClick = { onSelected(supportedPermissions) }, enabled = !busy && supportedPermissions.isNotEmpty()) { Text("Select all supported data") }
    TextButton(onClick = { onSelected(emptySet()) }, enabled = !busy && selected.isNotEmpty()) { Text("Clear selection") }
    Text("Selection includes cycle and reproductive health. Expand a category to choose individually. Clearing selection does not revoke existing access.", style = MaterialTheme.typography.bodySmall)
    healthDataCatalog.groupBy { it.group }.forEach { (group, types) ->
        val permissions = types.map { it.permission }.toSet().intersect(supportedPermissions)
        Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surface) {
            Column(Modifier.fillMaxWidth().padding(12.dp)) {
                Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    Checkbox(checked = permissions.isNotEmpty() && selected.containsAll(permissions),
                        onCheckedChange = { onSelected(if (it) selected + permissions else selected - permissions) },
                        enabled = !busy && permissions.isNotEmpty(),
                        modifier = Modifier.semantics { contentDescription = "Select $group read access" })
                    TextButton(onClick = { expanded = if (expanded == group) null else group }, modifier = Modifier.weight(1f)) {
                        Text("$group · ${permissions.intersect(granted).size}/${permissions.size} allowed ${if (expanded == group) "−" else "+"}", Modifier.fillMaxWidth())
                    }
                }
                if (expanded == group) types.groupBy { it.permission }.forEach { (permission, records) ->
                    Row {
                        Checkbox(checked = permission in selected, onCheckedChange = { onSelected(if (it) selected + permission else selected - permission) },
                            enabled = !busy && permission in supportedPermissions,
                            modifier = Modifier.semantics { contentDescription = "Select ${records.first().title} read access" })
                        Column(Modifier.weight(1f).padding(top = 8.dp)) {
                            Text(records.joinToString(" & ") { it.title })
                            Text(when { permission !in supportedPermissions -> "Unavailable on this phone"; permission in granted -> "Read access allowed"; else -> "Read access not allowed" }, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}

@Composable fun HealthOverviewContent(rows: List<HealthTypeOverview>) {
    Text("PRIVATE DATA OVERVIEW", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
    Text("Records in your selected date range", style = MaterialTheme.typography.titleLarge)
    Text("These are source record counts, not activity totals. Overlapping records from different apps may be included. No records does not mean a zero measurement.", style = MaterialTheme.typography.bodySmall)
    rows.groupBy { it.group }.forEach { (group, items) ->
        Text(group, style = MaterialTheme.typography.titleMedium)
        items.forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(row.title, modifier = Modifier.weight(1f))
                Text(if (row.records.count == 0) "No records" else "${row.records.count}${if (row.records.truncated) "+" else ""} records")
            }
        }
        HorizontalDivider()
    }
    Text("Up to 10,000 records per type are inspected per read; + means more are available. Detailed daily totals below cover steps and sleep only. Other measurements, medical documents and exercise route maps are not displayed in this preview.", style = MaterialTheme.typography.bodySmall)
}
