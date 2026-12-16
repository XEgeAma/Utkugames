package com.example.sokakhikayesi

data class Choice(val label: String, val next: String)

data class Scene(val text: String, val choices: List<Choice>)

object Story {
    val scenes: Map<String, Scene> = mapOf(
        "start" to Scene(
            text = "Gün batımında Los Santos benzeri bir sokak. Cebinde telefonun titriyor. Ekranda tek bir mesaj var: \"Gelmen lazım, Vinewood'da.\"",
            choices = listOf(
                Choice("Mesajı oku ve hemen yola çık", "yola_cik"),
                Choice("Mesajı görmezden gel, biraz dolaş", "dolas")
            )
        ),
        "yola_cik" to Scene(
            text = "Park edilmiş siyah bir araba dikkatini çekiyor. Anahtarlar kontağa takılı duruyor.",
            choices = listOf(
                Choice("Arabaya bin", "araba"),
                Choice("Yürüyerek git", "yuruyus")
            )
        ),
        "dolas" to Scene(
            text = "Sokakta palmiyelerin altında bir kafe var. Yanındaki masadaki adam sana bakıyor ve gülümsüyor.",
            choices = listOf(
                Choice("Adamın yanına otur", "adam"),
                Choice("Yoluna devam et", "yola_cik")
            )
        ),
        "araba" to Scene(
            text = "Direksiyon ellerinde, şehir ışıkları akıyor. Telefon yine titriyor: \"Acele et.\"",
            choices = listOf(
                Choice("Gaza bas", "son_kovalamaca"),
                Choice("Yavaş sür ve dikkatli ol", "son_sakin")
            )
        ),
        "yuruyus" to Scene(
            text = "Yürürken bir köşeden birkaç kişi çıkıyor. Biri seni durdurup 'Bunu sana bırakmamızı istediler' diyor ve bir zarf uzatıyor.",
            choices = listOf(
                Choice("Zarfı al", "son_sakin"),
                Choice("Geri dön", "dolas")
            )
        ),
        "adam" to Scene(
            text = "Adam masasında bir fotoğraf bırakıyor. Fotoğrafta sen varsın, ama bu gece nerede olduğunu hatırlamıyorsun.",
            choices = listOf(
                Choice("Fotoğrafı al ve yola çık", "yola_cik"),
                Choice("Sorular sorarak bekle", "son_sakin")
            )
        ),
        "son_kovalamaca" to Scene(
            text = "Arkandan sirenler yükseliyor. Hikâyenin ilk bölümü burada bitiyor. (Yakında devam edecek)",
            choices = listOf(
                Choice("Baştan başla", "start")
            )
        ),
        "son_sakin" to Scene(
            text = "Gecenin sessizliğinde yeni bir plan yapıyorsun. Hikâyenin ilk bölümü burada bitiyor. (Yakında devam edecek)",
            choices = listOf(
                Choice("Baştan başla", "start")
            )
        )
    )
}
