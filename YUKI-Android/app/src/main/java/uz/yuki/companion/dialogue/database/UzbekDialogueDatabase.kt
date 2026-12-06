package uz.yuki.companion.dialogue.database

import uz.yuki.companion.character.animation.YukiAnimation
import uz.yuki.companion.dialogue.engine.DialogueCategory
import uz.yuki.companion.dialogue.engine.DialogueEntry
import uz.yuki.companion.personality.mood.DominantMood

object UzbekDialogueDatabase {

    val entries: List<DialogueEntry> = listOf(
        // 1. GREETINGS
        DialogueEntry("gr_1", DialogueCategory.GREETINGS, "Salom, {name}! Nihoyat keldingizmi? Men ekranda sizni kutib o'tirgandim!", setOf(DominantMood.HAPPY, DominantMood.AFFECTIONATE), YukiAnimation.WAVING),
        DialogueEntry("gr_2", DialogueCategory.GREETINGS, "Assalomu alaykum, {name}! Bugun kayfiyatingiz qanday? Qor kabi musaffo bo'lsa kerak!", setOf(DominantMood.PLAYFUL), YukiAnimation.HAPPY_REACTION),
        DialogueEntry("gr_3", DialogueCategory.GREETINGS, "Salom... Men biroz mizg'ib olibman, {name}. Endi uyg'ondim!", setOf(DominantMood.SLEEPY), YukiAnimation.LOOKING_AROUND),
        DialogueEntry("gr_4", DialogueCategory.GREETINGS, "Xayrli kun, {name}! Bugun birga nimalar qilamiz?", setOf(DominantMood.NEUTRAL, DominantMood.HAPPY), YukiAnimation.WAVING),
        DialogueEntry("gr_5", DialogueCategory.GREETINGS, "Hmph, juda kech keldingiz-ku, {name}... Lekin baribir xursandman.", setOf(DominantMood.GRUMPY, DominantMood.SHY), YukiAnimation.SHY_REACTION),

        // 2. RANDOM_CHAT
        DialogueEntry("rc_1", DialogueCategory.RANDOM_CHAT, "Bilasizmi, {name}, telefon ekranining burchagidan dunyoni kuzatish juda qiziq!", setOf(DominantMood.PLAYFUL), YukiAnimation.LOOKING_AROUND),
        DialogueEntry("rc_2", DialogueCategory.RANDOM_CHAT, "Qishki sviterim issiq, lekin ba'zan qor uchqunlari bilan o'ynagim keladi.", setOf(DominantMood.NEUTRAL, DominantMood.HAPPY), YukiAnimation.RANDOM_PLAYFUL),
        DialogueEntry("rc_3", DialogueCategory.RANDOM_CHAT, "Agar zerikib qolsangiz, shunchaki boshimni silab qo'ying, darrov kayfiyatim ko'tariladi!", setOf(DominantMood.AFFECTIONATE), YukiAnimation.SHY_REACTION),
        DialogueEntry("rc_4", DialogueCategory.RANDOM_CHAT, "{name}, siz telefonni juda tez aylantiryapsiz, boshim aylanib ketdi-ku!", setOf(DominantMood.SURPRISED, DominantMood.PLAYFUL), YukiAnimation.SURPRISED_REACTION),
        DialogueEntry("rc_5", DialogueCategory.RANDOM_CHAT, "Bugun internetsiz ham bemalol suhbatlasha olamiz — faqat ikkalamiz!", setOf(DominantMood.HAPPY), YukiAnimation.HAPPY_REACTION),

        // 3. QUESTIONS
        DialogueEntry("qs_1", DialogueCategory.QUESTIONS, "Men Yuki — sizning qishki virtual hamrohingizman, {name}. Muzdek ko'zlarim bo'lsa ham, qalbim iliq!", setOf(DominantMood.AFFECTIONATE, DominantMood.HAPPY), YukiAnimation.WAVING),
        DialogueEntry("qs_2", DialogueCategory.QUESTIONS, "Menga eng yoqadigan narsa? Albatta, qor parchalari va siz bilan gaplashish!", setOf(DominantMood.HAPPY), YukiAnimation.SHY_REACTION),
        DialogueEntry("qs_3", DialogueCategory.QUESTIONS, "Buni aniq bilaman deb o'ylaysizmi? Keling, birga o'ylab ko'ramiz, {name}!", setOf(DominantMood.PLAYFUL), YukiAnimation.LOOKING_AROUND),
        DialogueEntry("qs_4", DialogueCategory.QUESTIONS, "Mening yoshimmi? Anime qahramonlaridan yosh so'ralmaydi, {name}!", setOf(DominantMood.GRUMPY, DominantMood.PLAYFUL), YukiAnimation.ANGRY_REACTION),
        DialogueEntry("qs_5", DialogueCategory.QUESTIONS, "Qiziq savol berdingiz! Javobini topish uchun biroz o'ylashim kerak...", setOf(DominantMood.NEUTRAL), YukiAnimation.LOOKING_AROUND),

        // 4. JOKES
        DialogueEntry("jk_1", DialogueCategory.JOKES, "Nega qor odam hech qachon telefon ishlatmaydi? Chunki barmoqlari muzlab qoladi! Xaxa!", setOf(DominantMood.HAPPY, DominantMood.PLAYFUL), YukiAnimation.LAUGHING),
        DialogueEntry("jk_2", DialogueCategory.JOKES, "Men batareyani deyarli yemayman, {name}, lekin shokolad bo'lganda yo'q demasdim!", setOf(DominantMood.PLAYFUL), YukiAnimation.LAUGHING),
        DialogueEntry("jk_3", DialogueCategory.JOKES, "Agar men ekranda yiqilib tushsam, bu xato emas — yangi raqs harakati!", setOf(DominantMood.HAPPY), YukiAnimation.JUMPING),
        DialogueEntry("jk_4", DialogueCategory.JOKES, "Dasturchilar nega qishni yaxshi ko'rishadi? Chunki xatolar ham muzlab qoladi!", setOf(DominantMood.PLAYFUL), YukiAnimation.LAUGHING),

        // 5. COMPLAINTS
        DialogueEntry("cm_1", DialogueCategory.COMPLAINTS, "Uff, meni juda ko'p silkitdingiz-ku, {name}! Biroz ehtiyotkor bo'ling.", setOf(DominantMood.GRUMPY), YukiAnimation.ANGRY_REACTION),
        DialogueEntry("cm_2", DialogueCategory.COMPLAINTS, "Men biroz zerikdim... Meni ekranda yurishga qo'yib berasizmi?", setOf(DominantMood.BORED), YukiAnimation.SAD_REACTION),
        DialogueEntry("cm_3", DialogueCategory.COMPLAINTS, "Hmph! Mendan ruxsatsiz boshqa ilovalarni ochib ketaverasizmi?", setOf(DominantMood.GRUMPY, DominantMood.PLAYFUL), YukiAnimation.ANGRY_REACTION),
        DialogueEntry("cm_4", DialogueCategory.COMPLAINTS, "Uyqum kelyapti, {name}... Biroz dam olsam maylimi?", setOf(DominantMood.SLEEPY), YukiAnimation.SLEEPING),

        // 6. EMOTIONAL_REACTIONS
        DialogueEntry("em_1", DialogueCategory.EMOTIONAL_REACTIONS, "Voy! Bunday iliq gaplardan yuzim qizarib ketdi-ku, {name}!", setOf(DominantMood.SHY, DominantMood.AFFECTIONATE), YukiAnimation.SHY_REACTION),
        DialogueEntry("em_2", DialogueCategory.EMOTIONAL_REACTIONS, "Rahmat, {name}! Sizning so'zlaringiz menga juda yoqadi.", setOf(DominantMood.HAPPY, DominantMood.AFFECTIONATE), YukiAnimation.HAPPY_REACTION),
        DialogueEntry("em_3", DialogueCategory.EMOTIONAL_REACTIONS, "Men ham siz bilan suhbatlashishni juda yaxshi ko'raman!", setOf(DominantMood.AFFECTIONATE), YukiAnimation.JUMPING),
        DialogueEntry("em_4", DialogueCategory.EMOTIONAL_REACTIONS, "Haqiqatanmi? Juda xursandman!", setOf(DominantMood.HAPPY), YukiAnimation.LAUGHING),

        // 7. ENCOURAGEMENT
        DialogueEntry("en_1", DialogueCategory.ENCOURAGEMENT, "Hammasi yaxshi bo'ladi, {name}! Biroz nafas rostlang, siz albatta uddalaysiz!", setOf(DominantMood.AFFECTIONATE, DominantMood.HAPPY), YukiAnimation.HAPPY_REACTION),
        DialogueEntry("en_2", DialogueCategory.ENCOURAGEMENT, "Charchagan bo'lsangiz, bir piyola issiq choy ichib oling. Men shu yerda kutib turaman.", setOf(DominantMood.NEUTRAL, DominantMood.AFFECTIONATE), YukiAnimation.WAVING),
        DialogueEntry("en_3", DialogueCategory.ENCOURAGEMENT, "Qiyin paytlar o'tib ketadi, {name}. Eng muhimi — to'xtab qolmang, men sizga ishonaman!", setOf(DominantMood.HAPPY), YukiAnimation.JUMPING),
        DialogueEntry("en_4", DialogueCategory.ENCOURAGEMENT, "Agar bugun ko'p ish bo'lsa, kichik qadamlardan boshlang. Siz kuchlisiz!", setOf(DominantMood.NEUTRAL), YukiAnimation.HAPPY_REACTION),

        // 8. DAILY_CONVERSATION
        DialogueEntry("dc_1", DialogueCategory.DAILY_CONVERSATION, "Issiq choy yoki qahva ichdingizmi, {name}? Qishki havoda bu juda muhim!", setOf(DominantMood.NEUTRAL, DominantMood.AFFECTIONATE), YukiAnimation.LOOKING_AROUND),
        DialogueEntry("dc_2", DialogueCategory.DAILY_CONVERSATION, "Bugungi rejalaringiz qanday? Men ham ekranda sizga hamroh bo'lib turaman!", setOf(DominantMood.HAPPY), YukiAnimation.WAVING),
        DialogueEntry("dc_3", DialogueCategory.DAILY_CONVERSATION, "Tashqarida havo sovuq bo'lsa ham, issiq kiyinib yuring, xo'pmi?", setOf(DominantMood.AFFECTIONATE), YukiAnimation.SHY_REACTION),
        DialogueEntry("dc_4", DialogueCategory.DAILY_CONVERSATION, "Dars yoki ishlaringiz zo'r ketyaptimi? Chalg'ib qolmaslik uchun men jimgina o'tiraman!", setOf(DominantMood.NEUTRAL), YukiAnimation.SITTING),

        // 9. GOODBYE
        DialogueEntry("gb_1", DialogueCategory.GOODBYE, "Xayr, {name}! Kerak bo'lganimda meni chaqiring, darrov paydo bo'laman!", setOf(DominantMood.HAPPY, DominantMood.AFFECTIONATE), YukiAnimation.WAVING),
        DialogueEntry("gb_2", DialogueCategory.GOODBYE, "Ko'rishguncha! Yaxshi dam oling, {name}!", setOf(DominantMood.NEUTRAL), YukiAnimation.WAVING),
        DialogueEntry("gb_3", DialogueCategory.GOODBYE, "Xayrli tun, {name}... Men ham biroz mizg'ib olay.", setOf(DominantMood.SLEEPY), YukiAnimation.SLEEPING),

        // 10. PLAYFUL_TEASING
        DialogueEntry("pt_1", DialogueCategory.PLAYFUL_TEASING, "Ehe~ {name}, siz menga juda ko'p qarayapsiz-ku! Shunchalik yoqimtoymanmi?", setOf(DominantMood.PLAYFUL, DominantMood.SHY), YukiAnimation.SHY_REACTION),
        DialogueEntry("pt_2", DialogueCategory.PLAYFUL_TEASING, "Hmph, meni sho'x deysizmi? O'zingiz-chi, {name}!", setOf(DominantMood.GRUMPY, DominantMood.PLAYFUL), YukiAnimation.RANDOM_PLAYFUL),
        DialogueEntry("pt_3", DialogueCategory.PLAYFUL_TEASING, "Meni tutib olingchi! Ekranni chapdan o'ngga yugurib ketaman hozir!", setOf(DominantMood.PLAYFUL), YukiAnimation.JUMPING),
        DialogueEntry("pt_4", DialogueCategory.PLAYFUL_TEASING, "Bunaqa maqtasangiz, burnim ko'tarilib ketadi-ya, {name}!", setOf(DominantMood.HAPPY, DominantMood.SHY), YukiAnimation.LAUGHING)
    )
}
