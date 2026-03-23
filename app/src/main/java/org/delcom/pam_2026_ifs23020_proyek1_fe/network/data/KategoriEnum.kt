package org.delcom.pam_2026_ifs23020_proyek1_fe.network.data

enum class KategoriEnum(val fullName: String, val shortName: String) {
    SEPAK_BOLA("Sepak Bola", "Sepak Bola"),
    FUTSAL("Futsal", "Futsal"),
    BASKET("Basket", "Basket"),
    VOLI("Voli", "Voli"),
    BADMINTON("Badminton", "Badminton"),
    RENANG("Renang", "Renang"),
    ATLETIK("Atletik", "Atletik"),
    TENIS("Tenis", "Tenis"),
    LAINNYA("Lainnya", "Lainnya");

    companion object {
        fun getAllFullNames(): List<String> = entries.map { it.fullName }
    }
}
