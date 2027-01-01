/*
 * Rechner
 * Copyright (c) 2027 Bolle - https://github.com/Bolle1987
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, version 3 of the License.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package digital.boll.rechner.feature.settings.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

private const val STYLE_ICON_SIZE = 24f

private const val STYLE_ICON_SCREEN =
  "M6,2h12c1.1,0 2,0.9 2,2v16c0,1.1 -0.9,2 -2,2H6c-1.1,0 -2,-0.9 -2,-2V4c0,-1.1 0.9,-2 2,-2z"

internal val CardsIcon = styleIcon(
  "Cards",
  "M5,4h14c1.1,0 2,0.9 2,2v3c0,1.1 -0.9,2 -2,2H5c-1.1,0 -2,-0.9 -2,-2V6c0,-1.1 0.9,-2 2,-2z" +
    "M5,13h14c1.1,0 2,0.9 2,2v3c0,1.1 -0.9,2 -2,2H5c-1.1,0 -2,-0.9 -2,-2v-3c0,-1.1 0.9,-2 2,-2z",
)

internal val ListIcon = styleIcon("List", "M4,5h16v2H4zM4,11h16v2H4zM4,17h16v2H4z")

internal val DialogIcon = styleIcon(
  "Dialog",
  STYLE_ICON_SCREEN + "M6,4v16h12V4z" +
    "M9,8h6c0.55,0 1,0.45 1,1v6c0,0.55 -0.45,1 -1,1H9c-0.55,0 -1,-0.45 -1,-1V9c0,-0.55 0.45,-1 1,-1z",
)

internal val SheetIcon = styleIcon("Sheet", STYLE_ICON_SCREEN + "M6,4v8h12V4z")

internal val BackupIcon = styleIcon(
  "Backup",
  "M15,22H6c-1.1,0,-2,-0.9,-2,-2V4c0,-1.1,0.9,-2,2,-2h8l6,6v6h-2V9h-5V4H6v16h9V22z" +
    "M21.36,16.71V18.95L18.41,16L17,17.41L19.95,20.37H17.71V22.37H23.36V16.71z",
)

private const val PENCIL_PATH =
  "M7.5 17.5l1 -4 10 -9.88Q19.12 3 20 3C21.89 3 22.82 5.3 21.5 6.62l-10 9.88zM17 5.12l3 3"

internal val EditIcon = pencilIcon(
  "Edit",
  "M12.5 5H5.5A2.5 2.5 0 0 0 3 7.5v11A2.5 2.5 0 0 0 5.5 21h11A2.5 2.5 0 0 0 19 18.5V12",
)

internal val RenameIcon = pencilIcon("Rename", "M1 3H5M3 3V21M1 21H5")

private fun pencilIcon(name: String, frame: String): ImageVector =
  ImageVector.Builder(name, STYLE_ICON_SIZE.dp, STYLE_ICON_SIZE.dp, STYLE_ICON_SIZE, STYLE_ICON_SIZE)
    .addPath(
      addPathNodes(frame + PENCIL_PATH),
      stroke = SolidColor(Color.Black),
      strokeLineWidth = 2f,
      strokeLineCap = StrokeCap.Round,
      strokeLineJoin = StrokeJoin.Round,
    )
    .build()

private fun styleIcon(name: String, path: String): ImageVector =
  ImageVector.Builder(name, STYLE_ICON_SIZE.dp, STYLE_ICON_SIZE.dp, STYLE_ICON_SIZE, STYLE_ICON_SIZE)
    .addPath(addPathNodes(path), pathFillType = PathFillType.EvenOdd, fill = SolidColor(Color.Black))
    .build()
