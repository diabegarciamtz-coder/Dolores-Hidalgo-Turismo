package mx.edu.utng.dmg.doloreshidalgoturismo

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.EaseOutCubic
import mx.edu.utng.dmg.doloreshidalgoturismo.data.model.PlaceEntity
import mx.edu.utng.doloreshidalgoturismo.utils.NavigationHelper
import mx.edu.utng.dmg.doloreshidalgoturismo.ui.components.getCategoryIcon


@Composable
fun PlaceCard(
    place: PlaceEntity,
    onClick: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onFavoriteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var visible by remember { mutableStateOf(false) }
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        visible = true
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(animationSpec = tween(500)) +
                slideInHorizontally(
                    initialOffsetX = { it },
                    animationSpec = tween(500, easing = EaseOutCubic)
                ),
        modifier = modifier
    ) {
        Card(
            modifier = Modifier
                .width(280.dp)
                .clickable { onClick() },
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                // 1. Fila: Nombre + Favorito
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(place.name, style = MaterialTheme.typography.titleMedium)
                    IconButton(onClick = onFavoriteClick) {
                        Icon(
                            imageVector = if (place.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Favorito",
                            tint = if (place.isFavorite) Color.Red else Color.Gray
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // 2. Categoría
                AssistChip(
                    onClick = { },
                    label = { Text(place.category) },
                    leadingIcon = {
                        Icon(
                            imageVector = getCategoryIcon(place.category),
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                )

                Spacer(modifier = Modifier.height(8.dp))

                // 3. Descripción
                Text(
                    text = place.description,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(12.dp))

                // 4. Botones - ESTO DEBE ESTAR DENTRO DEL COLUMN
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Botones izquierda
                    Row {
                        IconButton(onClick = { NavigationHelper.openGoogleMapsView(context, place) }) {
                            Icon(Icons.Default.Map, contentDescription = "Ver en Maps")
                        }
                        IconButton(onClick = { NavigationHelper.openGoogleMapsNavigation(context, place) }) {
                            Icon(Icons.Default.Navigation, contentDescription = "Navegar")
                        }
                        IconButton(onClick = { NavigationHelper.sharePlaceLocation(context, place) }) {
                            Icon(Icons.Default.Share, contentDescription = "Compartir")
                        }
                    }

                    // Botones derecha
                    Row {
                        IconButton(onClick = onEditClick) {
                            Icon(Icons.Default.Edit, contentDescription = "Editar")
                        }
                        IconButton(onClick = onDeleteClick) {
                            Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }
}