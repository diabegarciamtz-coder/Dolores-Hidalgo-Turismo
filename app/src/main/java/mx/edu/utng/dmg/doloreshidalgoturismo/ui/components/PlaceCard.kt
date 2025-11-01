package mx.edu.utng.dmg.doloreshidalgoturismo.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mx.edu.utng.dmg.doloreshidalgoturismo.data.model.PlaceEntity
import mx.edu.utng.dmg.doloreshidalgoturismo.utils.NavigationHelper

/**
 * Tarjeta individual de un lugar turístico con diseño mejorado
 * Muestra información completa y botones de acción intuitivos
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaceCard(
    place: PlaceEntity,
    onClick: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onFavoriteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Estados para la tarjeta
    var showDeleteConfirmation by remember { mutableStateOf(false) }
    var visible by remember { mutableStateOf(false) }
    val context = LocalContext.current

    // Animación de entrada
    LaunchedEffect(Unit) {
        visible = true
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(animationSpec = androidx.compose.animation.core.tween(500)) +
                slideInHorizontally(
                    initialOffsetX = { it },
                    animationSpec = androidx.compose.animation.core.tween(500, easing = androidx.compose.animation.core.EaseOutCubic)
                ),
        modifier = modifier
    ) {
        Card(
            modifier = Modifier
                .width(300.dp)
                .clickable { onClick() },
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface
            ),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                // ENCABEZADO: Nombre + Favorito
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    // Nombre del lugar
                    Text(
                        text = place.name,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        ),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 8.dp),
                        color = MaterialTheme.colorScheme.primary
                    )

                    // Botón de favorito con animación
                    IconButton(
                        onClick = onFavoriteClick,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            imageVector = if (place.isFavorite) Icons.Default.Favorite
                            else Icons.Default.FavoriteBorder,
                            contentDescription = if (place.isFavorite) "Quitar de favoritos"
                            else "Agregar a favoritos",
                            tint = if (place.isFavorite) Color(0xFFFF6B6B)
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // CATEGORÍA Y COLOR
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Chip de categoría
                    AssistChip(
                        onClick = { },
                        label = {
                            Text(
                                place.category.uppercase(),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Medium
                                )
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = getCategoryIcon(place.category),
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            labelColor = MaterialTheme.colorScheme.onSecondaryContainer
                        ),
                        shape = RoundedCornerShape(8.dp)
                    )

                    // Indicador de color del marcador
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color(android.graphics.Color.parseColor(place.markerColor)))
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // DESCRIPCIÓN
                Text(
                    text = place.description,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 20.sp,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                // BOTONES DE ACCIÓN
                ActionButtons(
                    place = place,
                    context = context,
                    onEditClick = onEditClick,
                    onDeleteClick = { showDeleteConfirmation = true }
                )
            }
        }
    }

    // Diálogo de confirmación para eliminar
    if (showDeleteConfirmation) {
        ConfirmationDialog(
            title = "Eliminar lugar turístico",
            message = "¿Estás seguro de que deseas eliminar '${place.name}'?\n\nEsta acción no se puede deshacer y perderás toda la información de este lugar.",
            icon = Icons.Default.Warning,
            confirmButtonText = "Eliminar definitivamente",
            dismissButtonText = "Cancelar",
            onConfirm = {
                onDeleteClick()
                showDeleteConfirmation = false
            },
            onDismiss = {
                showDeleteConfirmation = false
            }
        )
    }
}

/**
 * Botones de acción de la tarjeta
 */
@Composable
private fun ActionButtons(
    place: PlaceEntity,
    context: android.content.Context,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Botones de navegación y compartir
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            // Ver en Maps
            ActionButton(
                icon = Icons.Default.Map,
                contentDescription = "Ver en Google Maps",
                color = MaterialTheme.colorScheme.primary,
                onClick = { NavigationHelper.openGoogleMapsView(context, place) }
            )

            // Navegar
            ActionButton(
                icon = Icons.Default.Navigation,
                contentDescription = "Navegar hacia el lugar",
                color = MaterialTheme.colorScheme.secondary,
                onClick = { NavigationHelper.openGoogleMapsNavigation(context, place) }
            )

            // Compartir
            ActionButton(
                icon = Icons.Default.Share,
                contentDescription = "Compartir ubicación",
                color = MaterialTheme.colorScheme.tertiary,
                onClick = { NavigationHelper.sharePlaceLocation(context, place) }
            )
        }

        // Botones de gestión
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            // Editar
            ActionButton(
                icon = Icons.Default.Edit,
                contentDescription = "Editar lugar",
                color = MaterialTheme.colorScheme.primary,
                onClick = onEditClick
            )

            // Eliminar
            ActionButton(
                icon = Icons.Default.Delete,
                contentDescription = "Eliminar lugar",
                color = MaterialTheme.colorScheme.error,
                onClick = onDeleteClick
            )
        }
    }
}

/**
 * Botón de acción individual
 */
@Composable
private fun ActionButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    color: Color,
    onClick: () -> Unit
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier.size(40.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = color,
            modifier = Modifier.size(20.dp)
        )
    }
}

/**
 * Obtener icono según categoría del lugar
 */
fun getCategoryIcon(category: String): androidx.compose.ui.graphics.vector.ImageVector {
    return when (category.lowercase()) {
        "iglesia", "templo", "catedral" -> Icons.Default.AccountBalance
        "museo", "galería" -> Icons.Default.Museum
        "restaurante", "cafetería", "bar" -> Icons.Default.Restaurant
        "plaza", "parque", "jardín" -> Icons.Default.Park
        "monumento", "estatua" -> Icons.Default.Flag
        "hotel", "alojamiento" -> Icons.Default.Hotel
        "tienda", "comercio" -> Icons.Default.ShoppingCart
        "mercado", "bazar" -> Icons.Default.Store
        "histórico", "patrimonio" -> Icons.Default.History
        else -> Icons.Default.Place
    }
}