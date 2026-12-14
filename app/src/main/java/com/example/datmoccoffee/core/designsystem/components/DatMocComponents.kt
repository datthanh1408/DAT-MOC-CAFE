package com.example.datmoccoffee.core.designsystem.components

import androidx.compose.foundation.Image
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.material.icons.filled.LocalCafe
import com.example.datmoccoffee.R
import com.example.datmoccoffee.core.designsystem.theme.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.datmoccoffee.core.utils.CurrencyFormatter
import com.example.datmoccoffee.domain.model.Product

// Hiệu ứng Shimmer Loading cao cấp khi đang tải dữ liệu
@Composable
fun ShimmerProductGrid() {
    val transition = rememberInfiniteTransition(label = "shimmer")
    val translateAnim by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_anim"
    )
    val brush = Brush.linearGradient(
        colors = listOf(
            Color.LightGray.copy(alpha = 0.4f),
            Color.LightGray.copy(alpha = 0.15f),
            Color.LightGray.copy(alpha = 0.4f)
        ),
        start = Offset.Zero,
        end = Offset(x = translateAnim, y = translateAnim)
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        repeat(2) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(210.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(brush)
            )
        }
    }
}

// Thẻ sản phẩm Đạt Mộc cao cấp
@Composable
fun DatMocProductCard(
    product: Product,
    onClick: () -> Unit,
    onQuickAdd: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(if (androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp < 348) 1.86f else 1.12f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            ) {
                MenuPhoto(product, Modifier.fillMaxSize())
                // Điểm đánh giá
                Surface(
                    color = EspressoBrown.copy(alpha = 0.85f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = CaramelGold,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = product.rating.toString(),
                            color = SoftWhite,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = product.name,
                style = MaterialTheme.typography.titleMedium,
                minLines = 2,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = product.categoryName,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = CurrencyFormatter.formatVnd(product.basePrice),
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.secondary
                )

                FilledIconButton(
                    onClick = onQuickAdd,
                    modifier = Modifier.size(48.dp),
                    shape = CircleShape,
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Thêm nhanh",
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun DatMocStatusBadge(text: String, color: Color) {
    val ink = if (MaterialTheme.colorScheme.background == DarkBackground) {
        androidx.compose.ui.graphics.lerp(color, Color.White, 0.58f)
    } else {
        androidx.compose.ui.graphics.lerp(color, Color.Black, 0.25f)
    }
    Surface(
        color = color.copy(alpha = 0.14f),
        shape = RoundedCornerShape(50),
        border = androidx.compose.foundation.BorderStroke(1.dp, color.copy(alpha = 0.5f))
    ) {
        Text(
            text = text,
            color = ink,
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
        )
    }
}
private var cachedSheet: ImageBitmap? = null

private fun menuSheet(resources: android.content.res.Resources): ImageBitmap =
    cachedSheet ?: ImageBitmap.imageResource(resources, R.drawable.menu_photos).also { cachedSheet = it }

// The bundled photo sheet contains four columns and two rows in seed ID order.
@Composable
private fun MenuPhoto(product: Product, modifier: Modifier) {
    val index = listOf("P01", "P02", "P03", "P04", "P05", "P06", "P07", "P08").indexOf(product.id)
    if (index < 0) {
        Box(modifier, contentAlignment = Alignment.Center) {
            Icon(Icons.Default.LocalCafe, contentDescription = null)
            if (product.imageUrl.isNotBlank()) {
                AsyncImage(product.imageUrl, product.name, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
            }
        }
        return
    }
    val resources = LocalContext.current.resources
    val sheet = remember(resources) { menuSheet(resources) }
    val photo = remember(sheet, index) {
        val width = sheet.width / 4
        val height = sheet.height / 2
        BitmapPainter(
            sheet,
            srcOffset = IntOffset(index % 4 * width + 4, index / 4 * height + 4),
            srcSize = IntSize(width - 8, height - 8)
        )
    }
    Image(photo, product.name, modifier, contentScale = ContentScale.Crop)
}

@Composable
fun QuantityControl(count: Int, decrease: () -> Unit, increase: () -> Unit, allowRemove: Boolean = false) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = decrease, enabled = allowRemove || count > 1) {
            Icon(Icons.Default.Remove, contentDescription = "Giảm số lượng")
        }
        Text(count.toString(), style = MaterialTheme.typography.titleMedium)
        IconButton(onClick = increase) {
            Icon(Icons.Default.Add, contentDescription = "Tăng số lượng")
        }
    }
}
