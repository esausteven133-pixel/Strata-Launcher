package com.stratalauncher;
import android.content.Context;
import android.content.SharedPreferences;
import java.util.*;
public final class StrataText {
    static final String[] KEYS=new String[]{"Bienvenido a Strata Launcher","Ajustes de Strata Launcher","Tu pantalla de inicio, a tu manera.","Puedes volver a los ajustes manteniendo pulsada la pantalla de inicio durante 3 segundos.","Personalización","Apps de la pantalla principal","Elige los seis accesos de la pantalla principal","Fondo de pantalla","Elegir foto de fondo o restaurar la montaña","Blanco y negro del fondo","Activar o desactivar el efecto","Preferencias","Idioma","Clima y ubicación","Configurar el clima de WELCOME","Acceso a música","Permitir información de reproducción","Launcher predeterminado","Seleccionar la aplicación de inicio","Aceptar","Volver","Restaurar","Elegir aplicación","Idioma del sistema","Buscar ahora","Buscar aplicaciones","No se esta reproduciendo nada","Todas las apps","Resultados"};
    static final LinkedHashMap<String,String[]> MAP=new LinkedHashMap<>();
    static {
      MAP.put("es",KEYS);
      MAP.put("en",new String[]{"Welcome to Strata Launcher","Strata Launcher Settings","Your home screen, your way.","You can return to settings by holding the home screen for 3 seconds.","Customization","Home screen apps","Choose the six home screen shortcuts","Wallpaper","Choose a photo or restore the mountain","Black and white wallpaper","Turn the effect on or off","Preferences","Language","Weather and location","Configure WELCOME weather","Music access","Allow playback information","Default launcher","Choose the home app","Accept","Back","Restore","Choose app","System language","Search now","Search apps","Nothing is playing","All apps","Results"});
      MAP.put("pt",new String[]{"Bem-vindo ao Strata Launcher","Configurações do Strata Launcher","Sua tela inicial, do seu jeito.","Você pode voltar às configurações mantendo a tela inicial pressionada por 3 segundos.","Personalização","Apps da tela inicial","Escolha os seis atalhos da tela inicial","Papel de parede","Escolher foto ou restaurar a montanha","Fundo em preto e branco","Ativar ou desativar o efeito","Preferências","Idioma","Clima e localização","Configurar o clima de WELCOME","Acesso à música","Permitir informações de reprodução","Launcher padrão","Escolher o app de início","Aceitar","Voltar","Restaurar","Escolher app","Idioma do sistema","Buscar agora","Buscar aplicativos","Nada está tocando","Todos os apps","Resultados"});
      MAP.put("fr",new String[]{"Bienvenue dans Strata Launcher","Paramètres de Strata Launcher","Votre écran d’accueil, à votre façon.","Maintenez l’écran d’accueil pendant 3 secondes pour revenir aux paramètres.","Personnalisation","Applications de l’accueil","Choisir les six raccourcis de l’accueil","Fond d’écran","Choisir une photo ou restaurer la montagne","Fond en noir et blanc","Activer ou désactiver l’effet","Préférences","Langue","Météo et localisation","Configurer la météo de WELCOME","Accès à la musique","Autoriser les informations de lecture","Lanceur par défaut","Choisir l’application d’accueil","Accepter","Retour","Restaurer","Choisir une application","Langue du système","Rechercher","Rechercher des applications","Aucune lecture en cours","Toutes les applications","Résultats"});
      MAP.put("de",new String[]{"Willkommen bei Strata Launcher","Strata Launcher Einstellungen","Dein Startbildschirm, wie du ihn möchtest.","Halte den Startbildschirm 3 Sekunden gedrückt, um die Einstellungen zu öffnen.","Anpassung","Apps auf dem Startbildschirm","Wähle die sechs Verknüpfungen","Hintergrundbild","Foto wählen oder Bergmotiv wiederherstellen","Schwarz-Weiß-Hintergrund","Effekt ein- oder ausschalten","Einstellungen","Sprache","Wetter und Standort","WELCOME-Wetter einrichten","Musikzugriff","Wiedergabeinformationen erlauben","Standard-Launcher","Start-App auswählen","Akzeptieren","Zurück","Wiederherstellen","App auswählen","Systemsprache","Jetzt suchen","Apps suchen","Keine Wiedergabe","Alle Apps","Ergebnisse"});
      MAP.put("it",new String[]{"Benvenuto in Strata Launcher","Impostazioni di Strata Launcher","La tua schermata iniziale, come vuoi tu.","Tieni premuta la schermata iniziale per 3 secondi per tornare alle impostazioni.","Personalizzazione","App della schermata iniziale","Scegli i sei collegamenti iniziali","Sfondo","Scegli una foto o ripristina la montagna","Sfondo in bianco e nero","Attiva o disattiva l’effetto","Preferenze","Lingua","Meteo e posizione","Configura il meteo di WELCOME","Accesso alla musica","Consenti informazioni di riproduzione","Launcher predefinito","Scegli l’app della schermata iniziale","Accetta","Indietro","Ripristina","Scegli app","Lingua del sistema","Cerca ora","Cerca app","Nessuna riproduzione","Tutte le app","Risultati"});
      MAP.put("ja",new String[]{"Strata Launcherへようこそ","Strata Launcherの設定","ホーム画面を自分好みに。","ホーム画面を3秒間長押しすると設定に戻れます。","カスタマイズ","ホーム画面のアプリ","ホーム画面の6つのショートカットを選択","壁紙","写真を選択または山の壁紙に戻す","白黒の壁紙","効果のオンとオフを切り替える","環境設定","言語","天気と位置情報","WELCOMEの天気を設定","音楽へのアクセス","再生情報を許可","既定のランチャー","ホームアプリを選択","同意する","戻る","復元","アプリを選択","システムの言語","今すぐ検索","アプリを検索","再生中の曲はありません","すべてのアプリ","結果"});
      MAP.put("ko",new String[]{"Strata Launcher에 오신 것을 환영합니다","Strata Launcher 설정","홈 화면을 원하는 대로.","홈 화면을 3초간 길게 누르면 설정으로 돌아올 수 있습니다.","맞춤 설정","홈 화면 앱","홈 화면 바로가기 6개 선택","배경화면","사진 선택 또는 산 배경 복원","흑백 배경","효과 켜기 또는 끄기","환경설정","언어","날씨 및 위치","WELCOME 날씨 설정","음악 접근","재생 정보 허용","기본 런처","홈 앱 선택","확인","뒤로","복원","앱 선택","시스템 언어","지금 검색","앱 검색","재생 중인 음악 없음","모든 앱","결과"});
      MAP.put("zh-CN",new String[]{"欢迎使用 Strata Launcher","Strata Launcher 设置","让主屏幕符合你的风格。","长按主屏幕 3 秒即可返回设置。","个性化","主屏幕应用","选择六个主屏幕快捷方式","壁纸","选择照片或恢复山景","黑白壁纸","开启或关闭效果","偏好设置","语言","天气和位置","设置 WELCOME 天气","音乐访问权限","允许播放信息","默认启动器","选择主屏幕应用","确定","返回","恢复","选择应用","系统语言","立即搜索","搜索应用","没有正在播放的内容","所有应用","结果"});
      MAP.put("zh-TW",new String[]{"歡迎使用 Strata Launcher","Strata Launcher 設定","打造自己的主畫面。","長按主畫面 3 秒即可返回設定。","個人化","主畫面應用程式","選擇六個主畫面捷徑","桌布","選擇照片或還原山景","黑白桌布","開啟或關閉效果","偏好設定","語言","天氣與位置","設定 WELCOME 天氣","音樂存取權","允許播放資訊","預設啟動器","選擇主畫面應用程式","確定","返回","還原","選擇應用程式","系統語言","立即搜尋","搜尋應用程式","目前沒有播放內容","所有應用程式","結果"});
      MAP.put("ru",new String[]{"Добро пожаловать в Strata Launcher","Настройки Strata Launcher","Ваш рабочий стол на ваш вкус.","Удерживайте главный экран 3 секунды, чтобы вернуться в настройки.","Персонализация","Приложения главного экрана","Выберите шесть ярлыков","Обои","Выбрать фото или вернуть горы","Чёрно-белые обои","Включить или выключить эффект","Предпочтения","Язык","Погода и местоположение","Настроить погоду WELCOME","Доступ к музыке","Разрешить сведения о воспроизведении","Лаунчер по умолчанию","Выбрать домашнее приложение","Принять","Назад","Восстановить","Выбрать приложение","Язык системы","Искать сейчас","Поиск приложений","Ничего не воспроизводится","Все приложения","Результаты"});
      MAP.put("ar",new String[]{"مرحبًا بك في Strata Launcher","إعدادات Strata Launcher","شاشتك الرئيسية بطريقتك.","اضغط مطولًا على الشاشة الرئيسية لمدة 3 ثوانٍ للعودة إلى الإعدادات.","التخصيص","تطبيقات الشاشة الرئيسية","اختر اختصارات الشاشة الرئيسية الستة","خلفية الشاشة","اختر صورة أو استعد الجبل","خلفية بالأبيض والأسود","تشغيل التأثير أو إيقافه","التفضيلات","اللغة","الطقس والموقع","إعداد طقس WELCOME","الوصول إلى الموسيقى","السماح بمعلومات التشغيل","المشغل الافتراضي","اختر تطبيق الشاشة الرئيسية","قبول","رجوع","استعادة","اختيار تطبيق","لغة النظام","ابحث الآن","البحث عن التطبيقات","لا يتم تشغيل شيء","كل التطبيقات","النتائج"});
      MAP.put("hi",new String[]{"Strata Launcher में आपका स्वागत है","Strata Launcher की सेटिंग","अपनी होम स्क्रीन, अपने तरीके से।","सेटिंग में लौटने के लिए होम स्क्रीन को 3 सेकंड दबाएँ।","निजीकरण","होम स्क्रीन ऐप","होम स्क्रीन के छह शॉर्टकट चुनें","वॉलपेपर","फ़ोटो चुनें या पहाड़ वापस लाएँ","काला और सफ़ेद वॉलपेपर","प्रभाव चालू या बंद करें","प्राथमिकताएँ","भाषा","मौसम और स्थान","WELCOME का मौसम सेट करें","संगीत की अनुमति","प्लेबैक जानकारी की अनुमति दें","डिफ़ॉल्ट लॉन्चर","होम ऐप चुनें","स्वीकार करें","वापस","बहाल करें","ऐप चुनें","सिस्टम की भाषा","अभी खोजें","ऐप खोजें","कुछ नहीं चल रहा","सभी ऐप","परिणाम"});
      MAP.put("id",new String[]{"Selamat datang di Strata Launcher","Pengaturan Strata Launcher","Layar utama sesuai keinginanmu.","Tahan layar utama selama 3 detik untuk kembali ke pengaturan.","Personalisasi","Aplikasi layar utama","Pilih enam pintasan layar utama","Wallpaper","Pilih foto atau pulihkan gunung","Latar hitam putih","Aktifkan atau nonaktifkan efek","Preferensi","Bahasa","Cuaca dan lokasi","Atur cuaca WELCOME","Akses musik","Izinkan informasi pemutaran","Launcher bawaan","Pilih aplikasi beranda","Terima","Kembali","Pulihkan","Pilih aplikasi","Bahasa sistem","Cari sekarang","Cari aplikasi","Tidak ada yang diputar","Semua aplikasi","Hasil"});
      MAP.put("tr",new String[]{"Strata Launcher’a hoş geldiniz","Strata Launcher ayarları","Ana ekranınız, sizin tarzınız.","Ayarlara dönmek için ana ekrana 3 saniye basılı tutun.","Kişiselleştirme","Ana ekran uygulamaları","Altı ana ekran kısayolunu seçin","Duvar kâğıdı","Fotoğraf seçin veya dağı geri yükleyin","Siyah beyaz arka plan","Efekti açın veya kapatın","Tercihler","Dil","Hava durumu ve konum","WELCOME hava durumunu ayarlayın","Müzik erişimi","Oynatma bilgilerine izin verin","Varsayılan başlatıcı","Ana ekran uygulamasını seçin","Kabul et","Geri","Geri yükle","Uygulama seç","Sistem dili","Şimdi ara","Uygulama ara","Şu anda çalınmıyor","Tüm uygulamalar","Sonuçlar"});
    }
    public static String[] codes(){return MAP.keySet().toArray(new String[0]);}
    public static Locale locale(Context c){
        String tag=c.getSharedPreferences("style",0).getString("strataLanguage","");
        Locale l=tag.isEmpty()?Locale.getDefault():Locale.forLanguageTag(tag);
        if(l.getLanguage().equals("zh"))return Locale.forLanguageTag(l.getScript().equals("Hant")||l.getCountry().equals("TW")||l.getCountry().equals("HK")?"zh-TW":"zh-CN");
        return l;
    }
    static final Map<String,String[]> DARK_LABELS=new HashMap<>();
    static {
        DARK_LABELS.put("es","Modo oscuro|Cambiar la apariencia de los ajustes".split("\\|"));
        DARK_LABELS.put("en","Dark mode|Change the settings appearance".split("\\|"));
        DARK_LABELS.put("pt","Modo escuro|Alterar a aparência das configurações".split("\\|"));
        DARK_LABELS.put("fr","Mode sombre|Modifier l’apparence des paramètres".split("\\|"));
        DARK_LABELS.put("de","Dunkelmodus|Darstellung der Einstellungen ändern".split("\\|"));
        DARK_LABELS.put("it","Modalità scura|Modifica l’aspetto delle impostazioni".split("\\|"));
        DARK_LABELS.put("ja","ダークモード|設定の表示を変更".split("\\|"));
        DARK_LABELS.put("ko","다크 모드|설정 화면 모양 변경".split("\\|"));
        DARK_LABELS.put("zh-CN","深色模式|更改设置外观".split("\\|"));
        DARK_LABELS.put("zh-TW","深色模式|變更設定外觀".split("\\|"));
        DARK_LABELS.put("ru","Тёмный режим|Изменить оформление настроек".split("\\|"));
        DARK_LABELS.put("ar","الوضع الداكن|تغيير مظهر الإعدادات".split("\\|"));
        DARK_LABELS.put("hi","डार्क मोड|सेटिंग का स्वरूप बदलें".split("\\|"));
        DARK_LABELS.put("id","Mode gelap|Ubah tampilan pengaturan".split("\\|"));
        DARK_LABELS.put("tr","Koyu mod|Ayarların görünümünü değiştir".split("\\|"));
    }
    public static String get(Context c,String text){
        Locale l=locale(c);String tag=l.toLanguageTag();
        String[] darkLabels=DARK_LABELS.get(tag);if(darkLabels==null)darkLabels=DARK_LABELS.get(l.getLanguage());
        if(darkLabels==null)darkLabels=DARK_LABELS.get("en");
        if(text.equals("Modo oscuro"))return darkLabels[0];
        if(text.equals("Cambiar la apariencia de los ajustes"))return darkLabels[1];
        String[] values=MAP.get(tag);if(values==null)values=MAP.get(l.getLanguage());
        if(values==null)values=MAP.get("en");
        for(int i=0;i<KEYS.length;i++)if(KEYS[i].equals(text))return values[i];
        if(l.getLanguage().equals("es"))return text;
        int dot=text.indexOf(" "+(char)0xb7+" ");
        if(dot>0)return extra(l,text.substring(0,dot))+text.substring(dot);
        return extra(l,text);
    }
    static final String[] EXTRA_KEYS=new String[]{"Buenos","Buenas","días","tardes","noches","Soleado","Despejado","Parcialmente nublado","Nublado","Niebla","Tormenta","Nevando","Llovizna","Lluvioso","Clima variable","Clima sin activar","Clima no disponible","Ubicación pendiente","Ubicación no disponible","Activa clima en el menú"};
    static final Map<String,String[]> EXTRA=new HashMap<>();
    static {
        EXTRA.put("en",new String[]{"Good","Good","morning","afternoon","evening","Sunny","Clear","Partly cloudy","Cloudy","Fog","Storm","Snowing","Drizzle","Rainy","Variable weather","Weather disabled","Weather unavailable","Location pending","Location unavailable","Enable weather in settings"});
        EXTRA.put("pt",new String[]{"Bom","Boa","dia","tarde","noite","Ensolarado","Céu limpo","Parcialmente nublado","Nublado","Neblina","Tempestade","Nevando","Garoa","Chuvoso","Clima variável","Clima desativado","Clima indisponível","Localização pendente","Localização indisponível","Ative o clima nas configurações"});
        EXTRA.put("fr",new String[]{"Bonjour","Bonsoir","matin","après-midi","soir","Ensoleillé","Dégagé","Partiellement nuageux","Nuageux","Brouillard","Orage","Neige","Bruine","Pluvieux","Temps variable","Météo désactivée","Météo indisponible","Localisation en attente","Localisation indisponible","Activez la météo dans les paramètres"});
        EXTRA.put("de",new String[]{"Guten","Gute","Morgen","Nachmittag","Nacht","Sonnig","Klar","Teilweise bewölkt","Bewölkt","Nebel","Gewitter","Schnee","Nieselregen","Regnerisch","Wechselhaft","Wetter deaktiviert","Wetter nicht verfügbar","Standort ausstehend","Standort nicht verfügbar","Wetter in Einstellungen aktivieren"});
        EXTRA.put("it",new String[]{"Buongiorno","Buona","mattina","pomeriggio","notte","Soleggiato","Sereno","Parzialmente nuvoloso","Nuvoloso","Nebbia","Temporale","Nevica","Pioggerella","Piovoso","Tempo variabile","Meteo disattivato","Meteo non disponibile","Posizione in attesa","Posizione non disponibile","Attiva il meteo nelle impostazioni"});
        EXTRA.put("ja",new String[]{"おはよう","こんばんは","朝","午後","夜","晴れ","快晴","晴れ時々曇り","曇り","霧","雷雨","雪","小雨","雨","変わりやすい天気","天気は無効です","天気を取得できません","位置情報を取得中","位置情報なし","設定で天気を有効にしてください"});
        EXTRA.put("ko",new String[]{"좋은","좋은","아침","오후","밤","맑고 화창함","맑음","구름 조금","흐림","안개","폭풍","눈","이슬비","비","변덕스러운 날씨","날씨 꺼짐","날씨 정보 없음","위치 확인 중","위치 정보 없음","설정에서 날씨 켜기"});
        EXTRA.put("zh-CN",new String[]{"早上好","晚上好","早晨","下午","晚上","晴朗","晴","局部多云","阴","雾","雷暴","下雪","毛毛雨","下雨","天气多变","天气已关闭","天气不可用","等待位置","位置不可用","在设置中启用天气"});
        EXTRA.put("zh-TW",new String[]{"早安","晚安","早晨","下午","夜晚","晴朗","晴","局部多雲","陰","霧","雷雨","下雪","毛毛雨","下雨","天氣多變","天氣已關閉","天氣無法取得","等待位置","位置無法取得","在設定中啟用天氣"});
        EXTRA.put("ru",new String[]{"Доброе","Доброй","утро","день","ночи","Солнечно","Ясно","Переменная облачность","Пасмурно","Туман","Гроза","Снег","Морось","Дождь","Переменная погода","Погода отключена","Погода недоступна","Ожидание местоположения","Местоположение недоступно","Включите погоду в настройках"});
        EXTRA.put("ar",new String[]{"صباح","مساء","الصباح","بعد الظهر","الليل","مشمس","صافي","غائم جزئيًا","غائم","ضباب","عاصفة","ثلوج","رذاذ","ممطر","طقس متغير","الطقس معطل","الطقس غير متاح","الموقع قيد الانتظار","الموقع غير متاح","فعّل الطقس من الإعدادات"});
        EXTRA.put("hi",new String[]{"शुभ","शुभ","सुबह","दोपहर","रात","धूप","साफ़","आंशिक बादल","बादल","कोहरा","तूफ़ान","बर्फ़बारी","बूंदाबांदी","बारिश","बदलता मौसम","मौसम बंद","मौसम उपलब्ध नहीं","स्थान की प्रतीक्षा","स्थान उपलब्ध नहीं","सेटिंग में मौसम चालू करें"});
        EXTRA.put("id",new String[]{"Selamat","Selamat","pagi","siang","malam","Cerah","Langit cerah","Cerah berawan","Berawan","Kabut","Badai","Salju","Gerimis","Hujan","Cuaca berubah","Cuaca nonaktif","Cuaca tidak tersedia","Menunggu lokasi","Lokasi tidak tersedia","Aktifkan cuaca di pengaturan"});
        EXTRA.put("tr",new String[]{"İyi","İyi","sabahlar","günler","geceler","Güneşli","Açık","Parçalı bulutlu","Bulutlu","Sis","Fırtına","Kar yağıyor","Çisenti","Yağmurlu","Değişken hava","Hava durumu kapalı","Hava durumu yok","Konum bekleniyor","Konum yok","Ayarlardan havayı etkinleştirin"});
    }
    public static String extra(Locale l,String text){
        String[] a=EXTRA.get(l.toLanguageTag());if(a==null)a=EXTRA.get(l.getLanguage());
        if(a==null)a=EXTRA.get("en");
        for(int i=0;i<EXTRA_KEYS.length;i++)if(EXTRA_KEYS[i].equals(text))return a[i];
        return text;
    }
    public static String languageName(Context c){Locale l=locale(c);return l.getDisplayName(l);}
}
