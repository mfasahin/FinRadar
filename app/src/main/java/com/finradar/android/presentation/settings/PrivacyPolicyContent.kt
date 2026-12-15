package com.finradar.android.presentation.settings

object PrivacyPolicyContent {
    fun getTitle(lang: String) = when (lang) {
        "tr" -> "Gizlilik Politikası"
        "de" -> "Datenschutzerklärung"
        "fr" -> "Politique de Confidentialité"
        "es" -> "Política de Privacidad"
        "ar" -> "سياسة الخصوصية"
        "zh" -> "隐私政策"
        "ja" -> "プライバシーポリシー"
        "ru" -> "Политика конфиденциальности"
        else -> "Privacy Policy"
    }

    fun getLastUpdated(lang: String) = when (lang) {
        "tr" -> "Son Güncelleme: 15 Aralık 2026"
        "de" -> "Zuletzt aktualisiert: 15. Dezember 2026"
        "fr" -> "Dernière mise à jour : 15 décembre 2026"
        "es" -> "Última actualización: 15 de diciembre de 2026"
        "ar" -> "آخر تحديث: 15 ديسمبر 2026"
        "zh" -> "最后更新：2026年12月15日"
        "ja" -> "最終更新日：2026年12月15日"
        "ru" -> "Последнее обновление: 15 декабря 2026 г."
        else -> "Last Updated: December 15, 2026"
    }

    fun getSections(lang: String) = when (lang) {
        "tr" -> listOf(
            "1. Veri Gizliliği" to "FinRadar, gizliliğinize en üst düzeyde önem verir. Uygulamaya manuel olarak eklediğiniz hiçbir veri hiçbir uzak sunucuya gönderilmez.",
            "2. Veri İşleme" to "Tüm veri işleme doğrudan cihazınızda gerçekleşir. Abonelikler yalnızca sizin tarafınızdan manuel olarak eklenir; uygulama SMS'lerinizi veya diğer uygulamaların bildirimlerini okumaz. Eklediğiniz veriler şifreli yerel veritabanında saklanır.",
            "3. SQLCipher Güvenliği" to "Verileriniz, endüstri standardı olan AES-256 bit şifreleme ile SQLCipher kullanılarak korunur. Şifreleme anahtarı Android Keystore sisteminde güvenli bir şekilde saklanır.",
            "4. İzinler" to "Uygulama yalnızca 'Bildirim Gönderme' iznini ister. Bu izin, ödeme tarihi yaklaşan abonelikleriniz için hatırlatma göndermek amacıyla kullanılır. Uygulama SMS okuma veya bildirim erişimi izni istemez.",
            "5. Veri Silme" to "Uygulama sunucu tabanlı veri saklamaz. Verilerinizi silmek için uygulamayı cihazınızdan kaldırmanız veya 'Uygulama Ayarları > Depolama > Verileri Temizle' adımını izlemeniz yeterlidir. Bu işlem tüm kayıtlarınızı kalıcı olarak siler.",
            "6. Çocukların Gizliliği" to "FinRadar, 13 yaşın altındaki çocukları hedef almaz ve bilerek çocuklardan kişisel veri toplamaz.",
            "7. İletişim" to "Gizlilik politikamız hakkında sorularınız için bizimle iletişime geçebilirsiniz."
        )
        "de" -> listOf(
            "1. Datenschutz" to "FinRadar legt größten Wert auf Ihre Privatsphäre. Keine Daten, die Sie manuell in der App eingeben, werden an Remote-Server gesendet.",
            "2. Datenverarbeitung" to "Die gesamte Datenverarbeitung findet direkt auf Ihrem Gerät statt. Abonnements werden ausschließlich manuell von Ihnen hinzugefügt; die App liest weder Ihre SMS noch Benachrichtigungen anderer Apps. Ihre Daten werden in einer verschlüsselten lokalen Datenbank gespeichert.",
            "3. SQLCipher Sicherheit" to "Ihre Daten sind durch SQLCipher mit der branchenüblichen AES-256-Bit-Verschlüsselung geschützt. Der Verschlüsselungsschlüssel wird sicher im Android Keystore-System gespeichert.",
            "4. Berechtigungen" to "Die App fordert nur die Berechtigung 'Benachrichtigungen senden' an. Sie wird verwendet, um Sie an bevorstehende Abonnementzahlungen zu erinnern. Die App fordert keinen Benachrichtigungszugriff und keine SMS-Berechtigung an.",
            "5. Datenlöschung" to "Die App speichert keine serverseitigen Daten. Um Ihre Daten zu löschen, deinstallieren Sie einfach die App von Ihrem Gerät oder folgen Sie dem Schritt 'App-Einstellungen > Speicher > Daten löschen'. Dieser Vorgang löscht alle Ihre Aufzeichnungen dauerhaft.",
            "6. Privatsphäre von Kindern" to "FinRadar richtet sich nicht an Kinder unter 13 Jahren und sammelt nicht wissentlich personenbezogene Daten von Kindern.",
            "7. Kontakt" to "Bei Fragen zu unserer Datenschutzerklärung können Sie uns kontaktieren."
        )
        else -> listOf(
            "1. Data Privacy" to "FinRadar attaches the highest importance to your privacy. No data you enter manually in the app is sent to any remote server.",
            "2. Data Processing" to "All data processing takes place directly on your device. Subscriptions are added only manually by you; the app does not read your SMS messages or other apps' notifications. Your data is stored in an encrypted local database.",
            "3. SQLCipher Security" to "Your data is protected using SQLCipher with industry-standard AES-256 bit encryption. The encryption key is securely stored in the Android Keystore system.",
            "4. Permissions" to "The app only requests the 'Send Notifications' permission, used to remind you about upcoming subscription payments. It does not request notification access or SMS permissions.",
            "5. Data Deletion" to "The app does not store server-side data. To delete your data, simply uninstall the app from your device or follow the step 'App Settings > Storage > Clear Data'. This action permanently deletes all your records.",
            "6. Children's Privacy" to "FinRadar does not target children under the age of 13 and does not knowingly collect personal data from children.",
            "7. Contact" to "For questions about our privacy policy, please contact us."
        )
        // Other languages fall back to the English text.
    }
}
