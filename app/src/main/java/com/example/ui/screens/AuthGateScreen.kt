package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.auth.attemptAutoSignIn
import com.example.auth.onGoogleSignInClicked
import com.example.data.model.LegalContentCatalog
import com.example.ui.components.GoldGlassCard

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AuthGateScreen(onAuthSuccess: () -> Unit) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val credentialManager = remember(context) { CredentialManager.create(context) }

  var isLoading by remember { mutableStateOf(false) }
  var errorMessage by remember { mutableStateOf<String?>(null) }
  var visible by remember { mutableStateOf(false) }

  LaunchedEffect(Unit) {
    visible = true
    attemptAutoSignIn(
        context = context,
        credentialManager = credentialManager,
        onAuthSuccess = onAuthSuccess,
        onUnauthenticated = {},
        scope = scope,
    )
  }

  Box(
      modifier =
          Modifier.fillMaxSize()
              .background(MaterialTheme.colorScheme.background)
              .safeDrawingPadding(),
      contentAlignment = Alignment.Center,
  ) {
    Column(
        modifier =
            Modifier.widthIn(max = 560.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
      // Hero Chamber Banner with Sovereign Emblem Overlay
      Box(
          modifier =
              Modifier.fillMaxWidth()
                  .height(240.dp)
                  .clip(RoundedCornerShape(26.dp)),
      ) {
        Image(
            painter = painterResource(id = R.drawable.img_cairo_chamber_1796680575334),
            contentDescription = stringResource(R.string.counselor_full_title),
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
        )
        Box(
            modifier =
                Modifier.fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors =
                                listOf(
                                    MaterialTheme.colorScheme.background.copy(alpha = 0.25f),
                                    MaterialTheme.colorScheme.background.copy(alpha = 0.88f),
                                )
                        )
                    )
        )
        Row(
            modifier = Modifier.align(Alignment.BottomStart).padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
          Image(
              painter = painterResource(id = R.drawable.img_app_icon_emblem_1796680573888),
              contentDescription = null,
              modifier =
                  Modifier.size(56.dp)
                      .clip(CircleShape),
              contentScale = ContentScale.Crop,
          )
          Spacer(modifier = Modifier.width(12.dp))
          Column {
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.9f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)),
            ) {
              Text(
                  text = "جمهورية مصر العربية",
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
              )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.counselor_full_title),
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
          }
        }
      }

      AnimatedVisibility(
          visible = visible,
          enter = fadeIn() + slideInVertically { it / 6 },
      ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          Text(
              text = stringResource(R.string.counselor_subtitle),
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.primary,
              textAlign = TextAlign.Center,
          )

          Text(
              text =
                  "استشارات قانونية احترافية، تقييم ذكي فوري لقضيتك، وصياغة عقود ومرافعات بأعلى معايير الدقة والسرية.",
              style = MaterialTheme.typography.bodyLarge,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              textAlign = TextAlign.Center,
          )

          // Practice Areas Highlights
          FlowRow(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
              verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            LegalContentCatalog.practiceAreas.forEach { area ->
              Surface(
                  shape = RoundedCornerShape(50),
                  color = MaterialTheme.colorScheme.surface,
                  border =
                      BorderStroke(
                          1.dp,
                          MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
                      ),
              ) {
                Text(
                    text = area.titleAr,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                )
              }
            }
          }

          // Trust Pillars Card
          GoldGlassCard(highlighted = true, modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              TrustPillar(
                  icon = Icons.Filled.Lock,
                  label = "سرية تامة",
                  modifier = Modifier.weight(1f),
              )
              TrustPillar(
                  icon = Icons.Filled.AutoAwesome,
                  label = "تقييم ذكي",
                  modifier = Modifier.weight(1f),
              )
              TrustPillar(
                  icon = Icons.Filled.AccountBalance,
                  label = "القانون المصري",
                  modifier = Modifier.weight(1f),
              )
            }
          }

          if (!errorMessage.isNullOrBlank()) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.errorContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
              Text(
                  text = errorMessage.orEmpty(),
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onErrorContainer,
                  modifier = Modifier.padding(14.dp),
              )
            }
          }

          // Google Sign-In Primary CTA
          val buttonGradient =
              Brush.horizontalGradient(
                  listOf(
                      MaterialTheme.colorScheme.primary,
                      MaterialTheme.colorScheme.tertiary,
                  )
              )
          Button(
              onClick = {
                isLoading = true
                errorMessage = null
                onGoogleSignInClicked(
                    context = context,
                    credentialManager = credentialManager,
                    onAuthSuccess = {
                      isLoading = false
                      onAuthSuccess()
                    },
                    onAuthError = { msg ->
                      isLoading = false
                      errorMessage = msg
                    },
                    scope = scope,
                    onAuthCancelled = { isLoading = false },
                )
              },
              enabled = !isLoading,
              modifier =
                  Modifier.fillMaxWidth()
                      .heightIn(min = 56.dp)
                      .testTag("google_sign_in_button"),
              shape = RoundedCornerShape(18.dp),
              colors =
                  ButtonDefaults.buttonColors(
                      containerColor = Color.Transparent,
                      contentColor = MaterialTheme.colorScheme.onPrimary,
                  ),
              contentPadding = PaddingValues(0.dp),
          ) {
            Box(
                modifier =
                    Modifier.fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .background(buttonGradient, RoundedCornerShape(18.dp))
                        .padding(horizontal = 20.dp),
                contentAlignment = Alignment.Center,
            ) {
              if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = MaterialTheme.colorScheme.onPrimary,
                    strokeWidth = 2.5.dp,
                )
              } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Icon(
                      imageVector = Icons.Filled.VerifiedUser,
                      contentDescription = null,
                      modifier = Modifier.size(20.dp),
                  )
                  Spacer(modifier = Modifier.width(10.dp))
                  Text(
                      text = stringResource(R.string.auth_google_button),
                      style = MaterialTheme.typography.titleMedium,
                      fontWeight = FontWeight.Bold,
                  )
                }
              }
            }
          }

          Text(
              text = stringResource(R.string.auth_disclaimer),
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              textAlign = TextAlign.Center,
          )
        }
      }
    }
  }
}

@Composable
private fun TrustPillar(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    modifier: Modifier = Modifier,
) {
  Column(
      modifier = modifier,
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    Icon(
        imageVector = icon,
        contentDescription = label,
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(22.dp),
    )
    Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurface,
        textAlign = TextAlign.Center,
    )
  }
}
