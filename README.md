Struktur Proyek (MVC)
sistemparkir/
├── pom.xml
├── README.md
└── src/
    ├── main/
    │   ├── java/
    │   │   ├── module-info.java
    │   │   └── com/mycompany/sistemparkir/
    │   │       ├── Sistemparkir.java                      (Entry point, FXMLLoader & Dependency Injection)
    │   │       ├── model/                                 (Domain, aturan bisnis & File I/O)
    │   │       │   ├── AreaParkir.java
    │   │       │   ├── DapatAsuransi.java
    │   │       │   ├── DapatVoucherCuci.java
    │   │       │   ├── KendaraanListrik.java
    │   │       │   ├── KendaraanParkir.java
    │   │       │   ├── KendaraanRodaDua.java
    │   │       │   ├── KendaraanRodaEmpat.java
    │   │       │   ├── KendaraanTidakDitemukanException.java
    │   │       │   ├── LokasiGate.java
    │   │       │   ├── PemilikKendaraan.java
    │   │       │   └── TransaksiParkir.java
    │   │       ├── view/
    │   │       │   └── DialogHelper.java                  (Komponen Alert & Dialog)
    │   │       └── controller/
    │   │           └── DashboardController.java           (Pengendali alur UI & interaksi)
    │   └── resources/
    │       └── fxml/
    │           └── DashboardParkir.fxml                   (Layout antarmuka Dashboard)
    └── test/
        └── java/com/mycompany/sistemparkir/test/
            └── ModelTest.java                         (Pengujian lapisan Model)
