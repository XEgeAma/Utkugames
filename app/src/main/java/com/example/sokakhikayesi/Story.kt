package com.example.sokakhikayesi

data class Choice(val label: String, val next: String)

/** art: SceneView'in hangi atmosferi çizeceği ("dusk", "night", "cafe", "car", "chase"). */
data class Scene(val text: String, val art: String, val choices: List<Choice>)

object Story {
    /** Seçenek hedefi olarak kullanılırsa oyuncu serbest haritaya döner. */
    const val MAP = "map"

    val scenes: Map<String, Scene> = mapOf(
        "start" to Scene(
            text = "Gün batımında Los Santos benzeri bir sokak. Cebinde telefonun titriyor. Ekranda tek bir mesaj var: \"Gelmen lazım, Vinewood'da.\"",
            art = "dusk",
            choices = listOf(
                Choice("Mesajı oku ve hemen yola çık", MAP),
                Choice("Mesajı görmezden gel, biraz dolaş", MAP)
            )
        ),
        "yola_cik" to Scene(
            text = "Park edilmiş siyah bir araba dikkatini çekiyor. Anahtarlar kontağa takılı duruyor.",
            art = "car",
            choices = listOf(
                Choice("Arabaya bin", "araba"),
                Choice("Yürüyerek devam et", MAP)
            )
        ),
        "araba" to Scene(
            text = "Direksiyon ellerinde, şehir ışıkları akıyor. Telefon yine titriyor: \"Acele et.\"",
            art = "night",
            choices = listOf(
                Choice("Gaza bas", "son_kovalamaca"),
                Choice("Yavaş sür ve dikkatli ol", "son_sakin")
            )
        ),
        "dolas" to Scene(
            text = "Sokakta palmiyelerin altında bir kafe var. Yanındaki masadaki adam sana bakıyor ve gülümsüyor.",
            art = "cafe",
            choices = listOf(
                Choice("Adamın yanına otur", "adam"),
                Choice("Yoluna devam et", MAP)
            )
        ),
        "adam" to Scene(
            text = "Adam masasında bir fotoğraf bırakıyor. Fotoğrafta sen varsın, ama bu gece nerede olduğunu hatırlamıyorsun.",
            art = "cafe",
            choices = listOf(
                Choice("Fotoğrafı al ve yola çık", "yola_cik"),
                Choice("Sorular sorarak bekle", "son_sakin")
            )
        ),
        "yuruyus" to Scene(
            text = "Yürürken bir köşeden birkaç kişi çıkıyor. Biri seni durdurup 'Bunu sana bırakmamızı istediler' diyor ve bir zarf uzatıyor.",
            art = "dusk",
            choices = listOf(
                Choice("Zarfı al", "son_sakin"),
                Choice("Geri dön", MAP)
            )
        ),
        "son_kovalamaca" to Scene(
            text = "Arkandan sirenler yükseliyor. Hikâyenin ilk bölümü burada bitiyor. (Yakında devam edecek)",
            art = "chase",
            choices = listOf(
                Choice("Baştan başla", "start")
            )
        ),
        "son_sakin" to Scene(
            text = "Gecenin sessizliğinde yeni bir plan yapıyorsun. Hikâyenin ilk bölümü burada bitiyor. (Yakında devam edecek)",
            art = "night",
            choices = listOf(
                Choice("Baştan başla", "start")
            )
        )
    )
}
