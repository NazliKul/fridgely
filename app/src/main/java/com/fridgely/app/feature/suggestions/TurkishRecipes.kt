package com.fridgely.app.feature.suggestions

object TurkishRecipes {
    val all: List<Recipe> = listOf(
        // ==================== KAHVALTI (9 tarif) ====================
        Recipe(
            id = "menemen",
            title = "Menemen",
            category = RecipeCategory.BREAKFAST,
            ingredients = listOf("Domates", "Biber", "Yumurta", "Soğan", "Zeytinyağı"),
            steps = listOf(
                "Soğanı ve biberleri küçük doğrayıp zeytinyağında yumuşat.",
                "Doğranmış domatesleri ekleyip suyunu çekene kadar pişir.",
                "Yumurtaları kırıp hafifçe karıştırarak kıvam alana kadar pişir."
            )
        ),
        Recipe(
            id = "peynirli_omlet",
            title = "Peynirli Omlet",
            category = RecipeCategory.BREAKFAST,
            ingredients = listOf("Yumurta", "Peynir", "Süt", "Tereyağı", "Maydanoz"),
            steps = listOf(
                "Yumurtaları süt ile iyice çırp.",
                "Tereyağını tavada eritip karışımı dök ve kısık ateşte pişir.",
                "Peynir ve ince kıyılmış maydanoz ekleyip ikiye katla."
            )
        ),
        Recipe(
            id = "sahanda_yumurta",
            title = "Sahanda Yumurta",
            category = RecipeCategory.BREAKFAST,
            ingredients = listOf("Yumurta", "Tereyağı", "Tuz", "Pul Biber"),
            steps = listOf(
                "Tereyağını tavada köpürene kadar erit.",
                "Yumurtaları sarıları dağılmadan tavaya kır.",
                "Kısık ateşte pişirip üzerine tuz ve pul biber serp."
            )
        ),
        Recipe(
            id = "sucuklu_yumurta",
            title = "Sucuklu Yumurta",
            category = RecipeCategory.BREAKFAST,
            ingredients = listOf("Sucuk", "Yumurta", "Tereyağı", "Domates"),
            steps = listOf(
                "Sucukları dilimleyip tereyağında hafifçe kızart.",
                "İstersen ince domates dilimlerini ekleyip yumuşat.",
                "Yumurtaları kırıp istediğin kıvamda pişir."
            )
        ),
        Recipe(
            id = "patatesli_yumurta",
            title = "Patatesli Yumurta",
            category = RecipeCategory.BREAKFAST,
            ingredients = listOf("Patates", "Yumurta", "Soğan", "Zeytinyağı", "Maydanoz"),
            steps = listOf(
                "Patatesleri küçük küp doğrayıp zeytinyağında kızart.",
                "Soğanı ekleyip birkaç dakika daha sotele.",
                "Çırpılmış yumurtayı döküp pişir, üzerine maydanoz serp."
            )
        ),
        Recipe(
            id = "maydanozlu_krep",
            title = "Peynirli Krep",
            category = RecipeCategory.BREAKFAST,
            ingredients = listOf("Un", "Süt", "Yumurta", "Peynir", "Maydanoz"),
            steps = listOf(
                "Un, süt ve yumurtayı pürüzsüz bir hamur olana kadar çırp.",
                "Az yağlanmış tavada her iki yüzünü incecik pişir.",
                "İçine peynir ve maydanoz koyup rulo şeklinde sar."
            )
        ),
        Recipe(
            id = "gozleme",
            title = "Peynirli Gözleme",
            category = RecipeCategory.BREAKFAST,
            ingredients = listOf("Yufka", "Peynir", "Maydanoz", "Tereyağı"),
            steps = listOf(
                "Peynir ve ince kıyılmış maydanozu karıştır.",
                "Yufkanın yarısına iç harcı yayıp kapat.",
                "Tavada iki yüzünü kızartıp sıcakken tereyağı sür."
            )
        ),
        Recipe(
            id = "meyveli_yogurt",
            title = "Meyveli Yoğurt Kasesi",
            category = RecipeCategory.BREAKFAST,
            ingredients = listOf("Yoğurt", "Çilek", "Muz", "Elma", "Bal"),
            steps = listOf(
                "Yoğurdu kaseye alıp hafifçe çırp.",
                "Meyveleri dilimleyip üzerine yerleştir.",
                "Bal gezdirerek soğuk servis et."
            )
        ),
        Recipe(
            id = "cilbir",
            title = "Çılbır",
            category = RecipeCategory.BREAKFAST,
            ingredients = listOf("Yumurta", "Yoğurt", "Sarımsak", "Tereyağı", "Pul Biber"),
            steps = listOf(
                "Yoğurdu rendelenmiş sarımsakla karıştırıp tabağa yay.",
                "Yumurtaları kaynayan sirkeli suda poşe ederek pişir.",
                "Yoğurdun üzerine alıp pul biberli kızgın tereyağı gezdir."
            )
        ),

        // ==================== ÇORBA (9 tarif) ====================
        Recipe(
            id = "mercimek_corbasi",
            title = "Mercimek Çorbası",
            category = RecipeCategory.SOUP,
            ingredients = listOf("Kırmızı Mercimek", "Soğan", "Havuç", "Patates", "Salça", "Tereyağı"),
            steps = listOf(
                "Soğan, havuç ve patatesi doğrayıp tereyağında sotele.",
                "Salça ve yıkanmış mercimeği ekleyip üzerini geçecek kadar su koy.",
                "Sebzeler yumuşayınca blenderdan geçirip sıcak servis et."
            )
        ),
        Recipe(
            id = "yayla_corbasi",
            title = "Yayla Çorbası",
            category = RecipeCategory.SOUP,
            ingredients = listOf("Yoğurt", "Pirinç", "Yumurta", "Un", "Tereyağı", "Nane"),
            steps = listOf(
                "Pirinci suda yumuşayana kadar haşla.",
                "Yoğurt, un ve yumurtayı çırpıp sıcak sudan alarak terbiye et.",
                "Tencereye karıştırarak ekle; üzerine naneli tereyağı gezdir."
            )
        ),
        Recipe(
            id = "domates_corbasi",
            title = "Domates Çorbası",
            category = RecipeCategory.SOUP,
            ingredients = listOf("Domates", "Un", "Tereyağı", "Süt", "Sarımsak"),
            steps = listOf(
                "Tereyağında unu kokusu çıkana kadar kavur.",
                "Rendelenmiş domates ve sarımsağı ekleyip su ile pişir.",
                "Blenderdan geçirip sütü ekleyerek birkaç dakika daha kaynat."
            )
        ),
        Recipe(
            id = "ezogelin_corbasi",
            title = "Ezogelin Çorbası",
            category = RecipeCategory.SOUP,
            ingredients = listOf("Kırmızı Mercimek", "Bulgur", "Pirinç", "Soğan", "Salça", "Nane"),
            steps = listOf(
                "Soğanı salçayla kavurup mercimek, bulgur ve pirinci ekle.",
                "Suyunu koyup bakliyatlar iyice yumuşayana kadar pişir.",
                "Kuru nane ekleyip kıvamı koyuysa sıcak suyla aç."
            )
        ),
        Recipe(
            id = "tarhana_corbasi",
            title = "Tarhana Çorbası",
            category = RecipeCategory.SOUP,
            ingredients = listOf("Tarhana", "Salça", "Tereyağı", "Sarımsak", "Nane"),
            steps = listOf(
                "Tarhanayı soğuk suda topaksız aç.",
                "Tereyağında salça ve sarımsağı kavurup suyu ekle.",
                "Tarhanayı karıştırarak pişir, üzerine nane serp."
            )
        ),
        Recipe(
            id = "tavuk_suyu_corbasi",
            title = "Tavuk Suyu Çorbası",
            category = RecipeCategory.SOUP,
            ingredients = listOf("Tavuk Göğsü", "Şehriye", "Havuç", "Limon", "Maydanoz"),
            steps = listOf(
                "Tavuğu havuçla birlikte yumuşayana kadar haşla ve didikle.",
                "Süzülen suya şehriyeyi ekleyip pişir.",
                "Didiklenmiş tavuk, limon suyu ve maydanozla servis et."
            )
        ),
        Recipe(
            id = "sehriyeli_corba",
            title = "Domatesli Şehriye Çorbası",
            category = RecipeCategory.SOUP,
            ingredients = listOf("Şehriye", "Domates", "Salça", "Tereyağı", "Maydanoz"),
            steps = listOf(
                "Tereyağında salça ve rendelenmiş domatesi pişir.",
                "Suyunu ekleyip kaynayınca şehriyeyi ilave et.",
                "Şehriyeler yumuşayınca ince kıyılmış maydanozla servis et."
            )
        ),
        Recipe(
            id = "kabak_corbasi",
            title = "Kabak Çorbası",
            category = RecipeCategory.SOUP,
            ingredients = listOf("Kabak", "Patates", "Soğan", "Süt", "Dereotu", "Tereyağı"),
            steps = listOf(
                "Kabak, patates ve soğanı doğrayıp tereyağında hafifçe çevir.",
                "Suyunu ekleyip sebzeler yumuşayana kadar pişir.",
                "Blenderdan geçirip süt ve dereotu ekleyerek servis et."
            )
        ),
        Recipe(
            id = "mantar_corbasi",
            title = "Kremalı Mantar Çorbası",
            category = RecipeCategory.SOUP,
            ingredients = listOf("Mantar", "Soğan", "Un", "Süt", "Tereyağı", "Sarımsak"),
            steps = listOf(
                "Mantar, soğan ve sarımsağı tereyağında suyunu çekene kadar sotele.",
                "Unu ekleyip kısa süre kavurduktan sonra su ve sütü ilave et.",
                "Kıvam alana kadar kısık ateşte karıştırarak pişir."
            )
        ),

        // ==================== ANA YEMEK (9 tarif) ====================
        Recipe(
            id = "karniyarik",
            title = "Karnıyarık",
            category = RecipeCategory.MAIN,
            ingredients = listOf("Patlıcan", "Kıyma", "Domates", "Biber", "Soğan", "Sarımsak", "Maydanoz"),
            steps = listOf(
                "Patlıcanları alacalı soyup yumuşayana kadar kızart veya fırınla.",
                "Kıyma, soğan, sarımsak, biber ve domatesle iç harcı pişir.",
                "Patlıcanların arasını doldurup fırında 20 dakika pişir, maydanoz serp."
            )
        ),
        Recipe(
            id = "imam_bayildi",
            title = "İmam Bayıldı",
            category = RecipeCategory.MAIN,
            ingredients = listOf("Patlıcan", "Domates", "Biber", "Soğan", "Sarımsak", "Maydanoz", "Zeytinyağı"),
            steps = listOf(
                "Patlıcanları zeytinyağında yumuşayana kadar pişir.",
                "Soğan, sarımsak, biber ve domatesi zeytinyağında sotele.",
                "Harcı patlıcanlara doldurup az suyla kısık ateşte pişir."
            )
        ),
        Recipe(
            id = "tavuk_sote",
            title = "Tavuk Sote",
            category = RecipeCategory.MAIN,
            ingredients = listOf("Tavuk Göğsü", "Domates", "Biber", "Soğan", "Sarımsak", "Salça"),
            steps = listOf(
                "Kuşbaşı tavukları suyunu salıp çekene kadar sotele.",
                "Soğan, sarımsak ve biberi ekleyip yumuşat.",
                "Domates ve salçayı ilave edip suyunu hafifçe çekene kadar pişir."
            )
        ),
        Recipe(
            id = "kuru_fasulye",
            title = "Kuru Fasulye",
            category = RecipeCategory.MAIN,
            ingredients = listOf("Kuru Fasulye", "Soğan", "Salça", "Domates", "Tereyağı"),
            steps = listOf(
                "Islatılmış fasulyeleri yumuşayana kadar haşla.",
                "Tereyağında soğan, salça ve domatesi kavur.",
                "Fasulyeleri ve sıcak suyu ekleyip kıvam alana kadar pişir."
            )
        ),
        Recipe(
            id = "ispanak_yemegi",
            title = "Ispanak Yemeği",
            category = RecipeCategory.MAIN,
            ingredients = listOf("Ispanak", "Soğan", "Pirinç", "Salça", "Yoğurt", "Zeytinyağı"),
            steps = listOf(
                "Soğanı zeytinyağında kavurup salçayı ekle.",
                "Yıkanıp doğranmış ıspanağı ve pirinci ilave et.",
                "Az suyla kısık ateşte pişirip yoğurtla servis et."
            )
        ),
        Recipe(
            id = "pirasa_yemegi",
            title = "Pırasa Yemeği",
            category = RecipeCategory.MAIN,
            ingredients = listOf("Pırasa", "Havuç", "Pirinç", "Limon", "Zeytinyağı"),
            steps = listOf(
                "Havuç ve pırasayı zeytinyağında hafifçe sotele.",
                "Pirinç, sıcak su ve limon suyunu ekle.",
                "Sebzeler yumuşayana kadar kısık ateşte pişir."
            )
        ),
        Recipe(
            id = "kiymali_makarna",
            title = "Kıymalı Makarna",
            category = RecipeCategory.MAIN,
            ingredients = listOf("Makarna", "Kıyma", "Domates", "Soğan", "Sarımsak", "Salça"),
            steps = listOf(
                "Makarnayı tuzlu suda haşlayıp süz.",
                "Kıyma, soğan, sarımsak, salça ve domatesle sosu pişir.",
                "Makarnayı sosla harmanlayıp sıcak servis et."
            )
        ),
        Recipe(
            id = "taze_fasulye",
            title = "Zeytinyağlı Taze Fasulye",
            category = RecipeCategory.MAIN,
            ingredients = listOf("Taze Fasulye", "Domates", "Soğan", "Sarımsak", "Zeytinyağı"),
            steps = listOf(
                "Soğan ve sarımsağı zeytinyağında yumuşat.",
                "Ayıklanmış taze fasulye ve doğranmış domatesleri ekle.",
                "Kısık ateşte kendi suyunda yumuşayana kadar pişir."
            )
        ),
        Recipe(
            id = "patates_oturtma",
            title = "Patates Oturtma",
            category = RecipeCategory.MAIN,
            ingredients = listOf("Patates", "Kıyma", "Domates", "Biber", "Soğan", "Salça"),
            steps = listOf(
                "Patatesleri halka doğrayıp hafifçe kızart ve tepsiye diz.",
                "Kıyma, soğan, biber ve salçayla harcı pişirip üzerine yay.",
                "Domates dilimleri ekleyip az salçalı suyla fırınla."
            )
        ),

        // ==================== SALATA (9 tarif) ====================
        Recipe(
            id = "coban_salata",
            title = "Çoban Salata",
            category = RecipeCategory.SALAD,
            ingredients = listOf("Domates", "Salatalık", "Biber", "Soğan", "Maydanoz", "Limon", "Zeytinyağı"),
            steps = listOf(
                "Tüm sebzeleri küçük küp şeklinde doğra.",
                "İnce kıyılmış maydanozu ekle.",
                "Limon suyu ve zeytinyağı gezdirip karıştır."
            )
        ),
        Recipe(
            id = "cacik",
            title = "Cacık",
            category = RecipeCategory.SALAD,
            ingredients = listOf("Yoğurt", "Salatalık", "Sarımsak", "Nane", "Zeytinyağı"),
            steps = listOf(
                "Salatalığı küçük doğra veya rendele.",
                "Yoğurdu ezilmiş sarımsak ve az soğuk suyla çırp.",
                "Salatalığı ekleyip nane ve zeytinyağı ile servis et."
            )
        ),
        Recipe(
            id = "mevsim_salata",
            title = "Mevsim Salata",
            category = RecipeCategory.SALAD,
            ingredients = listOf("Marul", "Havuç", "Salatalık", "Domates", "Limon", "Zeytinyağı"),
            steps = listOf(
                "Marulu yıkayıp iri parçalar halinde doğra.",
                "Havuç rendesi, salatalık ve domatesi ekle.",
                "Limon suyu ve zeytinyağıyla harmanla."
            )
        ),
        Recipe(
            id = "kisir",
            title = "Kısır",
            category = RecipeCategory.SALAD,
            ingredients = listOf("Bulgur", "Domates", "Salatalık", "Maydanoz", "Soğan", "Salça", "Limon"),
            steps = listOf(
                "İnce bulguru sıcak suyla ıslatıp demlenmeye bırak.",
                "Salçayı ekleyip iyice yoğur.",
                "Doğranmış sebzeler, maydanoz ve limon suyuyla karıştır."
            )
        ),
        Recipe(
            id = "piyaz",
            title = "Piyaz",
            category = RecipeCategory.SALAD,
            ingredients = listOf("Kuru Fasulye", "Soğan", "Domates", "Maydanoz", "Yumurta", "Limon", "Zeytinyağı"),
            steps = listOf(
                "Haşlanmış fasulyeyi piyazlık doğranmış soğan ve domatesle karıştır.",
                "İnce kıyılmış maydanoz ve dilimlenmiş haşlanmış yumurta ekle.",
                "Limon suyu ve zeytinyağı gezdir."
            )
        ),
        Recipe(
            id = "havuc_tarator",
            title = "Havuç Tarator",
            category = RecipeCategory.SALAD,
            ingredients = listOf("Havuç", "Yoğurt", "Sarımsak", "Zeytinyağı", "Ceviz"),
            steps = listOf(
                "Rendelenmiş havuçları zeytinyağında yumuşayana kadar sotele.",
                "Soğuyunca sarımsaklı yoğurtla karıştır.",
                "Üzerine kırılmış ceviz serperek servis et."
            )
        ),
        Recipe(
            id = "gavurdagi_salatasi",
            title = "Gavurdağı Salatası",
            category = RecipeCategory.SALAD,
            ingredients = listOf("Domates", "Salatalık", "Biber", "Soğan", "Maydanoz", "Ceviz", "Zeytinyağı"),
            steps = listOf(
                "Sebzeleri çok küçük küpler halinde doğra.",
                "Maydanoz ve iri kırılmış cevizleri ekle.",
                "Zeytinyağı ve varsa nar ekşisiyle harmanla."
            )
        ),
        Recipe(
            id = "patates_salatasi",
            title = "Patates Salatası",
            category = RecipeCategory.SALAD,
            ingredients = listOf("Patates", "Soğan", "Maydanoz", "Limon", "Zeytinyağı", "Yumurta"),
            steps = listOf(
                "Patatesleri haşlayıp küp doğra.",
                "Soğan, maydanoz ve doğranmış haşlanmış yumurtayı ekle.",
                "Limon suyu ve zeytinyağı ile nazikçe karıştır."
            )
        ),
        Recipe(
            id = "semizotu_salatasi",
            title = "Yoğurtlu Semizotu Salatası",
            category = RecipeCategory.SALAD,
            ingredients = listOf("Semizotu", "Yoğurt", "Sarımsak", "Salatalık", "Zeytinyağı"),
            steps = listOf(
                "Semizotunu yıkayıp yapraklarını iri doğra.",
                "Yoğurdu sarımsak ve doğranmış salatalıkla çırp.",
                "Semizotuyla karıştırıp zeytinyağı gezdir."
            )
        ),

        // ==================== TATLI (9 tarif) ====================
        Recipe(
            id = "sutlac",
            title = "Sütlaç",
            category = RecipeCategory.DESSERT,
            ingredients = listOf("Süt", "Pirinç", "Şeker", "Un", "Tarçın"),
            steps = listOf(
                "Pirinci az suda yumuşayana kadar haşla.",
                "Süt ve şekeri ekleyip kaynat, az unla kıvam bağla.",
                "Kaselere paylaştırıp soğuyunca tarçın serp."
            )
        ),
        Recipe(
            id = "irmik_helvasi",
            title = "İrmik Helvası",
            category = RecipeCategory.DESSERT,
            ingredients = listOf("İrmik", "Tereyağı", "Süt", "Şeker", "Ceviz"),
            steps = listOf(
                "Tereyağında irmiği altın rengi alana kadar kavur.",
                "Süt ve şekeri sıcak olarak karıştırıp dikkatlice ekle.",
                "Suyunu çekince demlendirip cevizle servis et."
            )
        ),
        Recipe(
            id = "un_helvasi",
            title = "Un Helvası",
            category = RecipeCategory.DESSERT,
            ingredients = listOf("Un", "Tereyağı", "Şeker", "Süt", "Ceviz"),
            steps = listOf(
                "Unu tereyağında kısık ateşte sabırla kavur.",
                "Şekerli sıcak sütü yavaşça ekleyip karıştır.",
                "Kıvam alınca şekil verip cevizle süsle."
            )
        ),
        Recipe(
            id = "muhallebi",
            title = "Muhallebi",
            category = RecipeCategory.DESSERT,
            ingredients = listOf("Süt", "Şeker", "Un", "Tereyağı", "Vanilya"),
            steps = listOf(
                "Süt, şeker ve unu soğukken tencerede çırp.",
                "Orta ateşte göz göz olana kadar karıştırarak pişir.",
                "Ocaktan alıp tereyağı ve vanilya ekle, kaselere dök."
            )
        ),
        Recipe(
            id = "cilekli_magnolia",
            title = "Çilekli Magnolia",
            category = RecipeCategory.DESSERT,
            ingredients = listOf("Çilek", "Süt", "Şeker", "Un", "Yumurta", "Bisküvi"),
            steps = listOf(
                "Süt, şeker, un ve yumurta sarısıyla muhallebi pişir.",
                "Bisküvileri ufala ve çilekleri dilimle.",
                "Kaselere kat kat bisküvi, çilek ve muhallebi yerleştir."
            )
        ),
        Recipe(
            id = "elma_tatlisi",
            title = "Tarçınlı Elma Tatlısı",
            category = RecipeCategory.DESSERT,
            ingredients = listOf("Elma", "Şeker", "Tarçın", "Ceviz", "Yoğurt"),
            steps = listOf(
                "Elmaları ikiye bölüp çekirdeklerini temizle.",
                "Üzerine şeker ve tarçın serperek yumuşayana kadar pişir.",
                "Ilıyınca ceviz ve istersen süzme yoğurtla servis et."
            )
        ),
        Recipe(
            id = "muzlu_puding",
            title = "Muzlu Puding",
            category = RecipeCategory.DESSERT,
            ingredients = listOf("Muz", "Süt", "Şeker", "Un", "Kakao"),
            steps = listOf(
                "Süt, şeker, un ve kakaoyu karıştırarak pişir.",
                "Ilınınca ezilmiş muzu ekleyip pürüzsüz çırp.",
                "Kaselere alıp buzdolabında soğut."
            )
        ),
        Recipe(
            id = "revani",
            title = "Revani",
            category = RecipeCategory.DESSERT,
            ingredients = listOf("Yumurta", "Şeker", "Yoğurt", "İrmik", "Un", "Limon"),
            steps = listOf(
                "Yumurta, şeker, yoğurt, irmik ve unla keki çırpıp fırınla.",
                "Su, şeker ve limonla şerbeti kaynatıp ılıt.",
                "Fırından çıkan keki dilimleyip şerbeti dökerek dinlendir."
            )
        ),
        Recipe(
            id = "cikolatali_krep",
            title = "Meyveli Tatlı Krep",
            category = RecipeCategory.DESSERT,
            ingredients = listOf("Un", "Süt", "Yumurta", "Muz", "Çilek", "Bal"),
            steps = listOf(
                "Un, süt ve yumurtayı çırpıp tavada ince krepler pişir.",
                "İçine dilimlenmiş muz ve çilek yerleştir.",
                "Katlayıp üzerine bal gezdirerek servis et."
            )
        )
    )
}
