package dev.deadman.neondeck.ui.components

import android.R
import android.widget.Space
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.deadman.neondeck.data.local.entity.SoundEntity
import dev.deadman.neondeck.ui.theme.NeonDeckTheme

@Composable
fun SoundCard(
    sound: SoundEntity,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
){
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.background)
            .border(
                width = if (sound.isPlaying) 1.5.dp else 1.dp,
                color = if(sound.isPlaying) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
                shape = RoundedCornerShape(8.dp)
            )
            .clickable {onClick}
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ){
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(color = MaterialTheme.colorScheme.primary)
        )

        Spacer(modifier = Modifier.width(16.dp))

        Column(
            modifier = Modifier.weight(1f)
                .background(color = MaterialTheme.colorScheme.secondary)
        ) {
            Text(
                text = sound.title,
                color = Color.White,
                fontSize = 16.sp
            )
            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "${sound.duration} * ${sound.fileFormat}",
                fontSize = 13.sp
            )

        }

    }
}

@Preview
@Composable
fun SoundCardPreview() {
    val sound = SoundEntity(
        title = "New Sound",
        duration = 2f,
        filePath = "/some/file/path",
        fileFormat = "wav",
    )
    NeonDeckTheme() {
        SoundCard(sound = sound, onClick = {})
    }
}