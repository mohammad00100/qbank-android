package shop.jokerx.qbank.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.valentinilk.shimmer.shimmer

/**
 * Facebook-grade animated shimmer loading skeleton powered by compose-shimmer.
 */
@Composable
fun PostCardSkeleton() {
    val bone = MaterialTheme.colorScheme.surfaceVariant
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .shimmer()
            .padding(vertical = 14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(Modifier.size(42.dp).clip(CircleShape).background(bone))
            Spacer(Modifier.width(12.dp))
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(Modifier.width(136.dp).height(12.dp).clip(RoundedCornerShape(6.dp)).background(bone))
                Box(Modifier.width(84.dp).height(10.dp).clip(RoundedCornerShape(6.dp)).background(bone))
            }
        }
        Spacer(Modifier.height(14.dp))
        Box(Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(14.dp).clip(RoundedCornerShape(6.dp)).background(bone))
        Spacer(Modifier.height(8.dp))
        Box(Modifier.fillMaxWidth(0.75f).padding(horizontal = 16.dp).height(14.dp).clip(RoundedCornerShape(6.dp)).background(bone))
        Spacer(Modifier.height(14.dp))
        Box(Modifier.fillMaxWidth().height(210.dp).background(bone))
    }
}
