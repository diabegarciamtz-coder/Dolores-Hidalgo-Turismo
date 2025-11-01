package mx.edu.utng.dmg.doloreshidalgoturismo.ui.componentspackage

import androidx.compose.ui.Alignment
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mx.edu.utng.dmg.doloreshidalgoturismo.ui.viewmodel.PlaceStatistics

/**
 * Panel de estadísticas mejorado con diseño de tarjetas métricas
 * Muestra resumen completo de los lugares turísticos
 */
@Composable
fun StatisticsPanel(
    statistics: PlaceStatistics,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.1f),
                shape = RoundedCornerShape(16.dp)
            )
            .padding(16.dp)
    ) {
        // TÍTULO DE LA SECCIÓN
        Text(
            text = "📊 Estadísticas de Lugares",
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold
            ),
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        // PRIMERA FILA DE MÉTRICAS
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Total de lugares
            MetricCard(
                title = "Total",
                value = statistics.totalPlaces.toString(),
                subtitle = "lugares registrados",
                icon = Icons.Default.Place,
                iconColor = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f)
            )

            // Lugares favoritos
            MetricCard(
                title = "Favoritos",
                value = statistics.favoriteCount.toString(),
                subtitle = "lugares destacados",
                icon = Icons.Default.Favorite,
                iconColor = Color(0xFFFF6B6B),
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // SEGUNDA FILA DE MÉTRICAS
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Categoría más popular
            if (statistics.categoryCounts.isNotEmpty()) {
                val mostPopular = statistics.categoryCounts.maxByOrNull { it.value }
                mostPopular?.let { (category, count) ->
                    MetricCard(
                        title = "Categoría Popular",
                        value = category,
                        subtitle = "$count lugares",
                        icon = Icons.Default.TrendingUp,
                        iconColor = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.weight(1f)
                    )
                } ?: run {
                    MetricCard(
                        title = "Categorías",
                        value = "0",
                        subtitle = "sin datos",
                        icon = Icons.Default.Category,
                        iconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Último agregado
            statistics.mostRecentPlace?.let { place ->
                MetricCard(
                    title = "Último Agregado",
                    value = place.name.take(12) + if (place.name.length > 12) "..." else "",
                    subtitle = place.category,
                    icon = Icons.Default.Schedule,
                    iconColor = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.weight(1f)
                )
            } ?: run {
                MetricCard(
                    title = "Último",
                    value = "Ninguno",
                    subtitle = "sin lugares",
                    icon = Icons.Default.Schedule,
                    iconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // DISTRIBUCIÓN POR CATEGORÍAS (si hay datos)
        if (statistics.categoryCounts.isNotEmpty()) {
            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Distribución por Categorías",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Medium
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Lista de categorías
            CategoryDistribution(
                categoryCounts = statistics.categoryCounts,
                totalPlaces = statistics.totalPlaces,
                modifier = Modifier.fillMaxWidth()
            )
        }

        // MENSAJE SI NO HAY LUGARES
        if (statistics.totalPlaces == 0) {
            Spacer(modifier = Modifier.height(16.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(12.dp)
                    )
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.Explore,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(32.dp)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "No hay lugares registrados",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = "Agrega tu primer lugar turístico",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

/**
 * Tarjeta individual de métrica
 */
@Composable
private fun MetricCard(
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    iconColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.Start
        ) {
            // Icono y título
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier.size(16.dp)
                )

                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Medium
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Valor principal
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                ),
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            // Subtítulo
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Distribución de categorías
 */
@Composable
private fun CategoryDistribution(
    categoryCounts: Map<String, Int>,
    totalPlaces: Int,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // Mostrar máximo 5 categorías principales
        val topCategories = categoryCounts.toList()
            .sortedByDescending { it.second }
            .take(5)

        topCategories.forEach { (category, count) ->
            CategoryRow(
                category = category,
                count = count,
                total = totalPlaces,
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Mostrar "otros" si hay más categorías
        if (categoryCounts.size > 5) {
            val otherCount = totalPlaces - topCategories.sumOf { it.second }
            if (otherCount > 0) {
                CategoryRow(
                    category = "Otros",
                    count = otherCount,
                    total = totalPlaces,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

/**
 * Fila individual de categoría
 */
@Composable
private fun CategoryRow(
    category: String,
    count: Int,
    total: Int,
    modifier: Modifier = Modifier
) {
    val percentage = if (total > 0) (count.toFloat() / total * 100) else 0f

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Nombre de categoría
        Text(
            text = category,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        // Barra de progreso
        Box(
            modifier = Modifier
                .weight(2f)
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(percentage / 100f)
                    .clip(RoundedCornerShape(4.dp))
                    .background(MaterialTheme.colorScheme.primary)
            )
        }

        // Porcentaje y conteo
        Text(
            text = "${percentage.toInt()}%",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(32.dp),
            textAlign = TextAlign.End
        )

        Text(
            text = count.toString(),
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold
            ),
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.width(20.dp),
            textAlign = TextAlign.End
        )
    }
}