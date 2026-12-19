package com.tavsanorman.game
data class Platform(val x: Float, val y: Float, val width: Float)
data class LevelData(val name: String, val length: Float, val platforms: List<Platform>, val carrots: List<Float>, val enemies: List<Float>)
object Levels {
    val all = listOf(
        LevelData("Yeşil Orman",2200f,listOf(Platform(0f,.82f,2200f),Platform(430f,.68f,170f),Platform(760f,.58f,190f),Platform(1180f,.70f,190f),Platform(1580f,.60f,210f)),listOf(250f,480f,550f,810f,900f,1230f,1300f,1640f,1730f,1950f),listOf(650f,1050f,1450f,1850f)),
        LevelData("Mantar Vadisi",2600f,listOf(Platform(0f,.82f,2600f),Platform(350f,.67f,180f),Platform(700f,.56f,180f),Platform(1080f,.68f,220f),Platform(1510f,.55f,190f),Platform(1940f,.66f,230f),Platform(2300f,.55f,180f)),listOf(210f,390f,750f,820f,1130f,1240f,1560f,1660f,1990f,2110f,2350f,2440f),listOf(580f,970f,1380f,1810f,2210f)),
        LevelData("Havuç Kalesi",3000f,listOf(Platform(0f,.82f,3000f),Platform(400f,.66f,200f),Platform(820f,.54f,200f),Platform(1240f,.66f,220f),Platform(1690f,.53f,210f),Platform(2140f,.65f,220f),Platform(2600f,.53f,220f)),listOf(230f,450f,520f,870f,950f,1290f,1390f,1740f,1830f,2190f,2280f,2650f,2740f),listOf(620f,1080f,1510f,1980f,2450f,2850f))
    )
}
