sistemparkir/
├── README.md
└── src/
    ├── main/
    │   ├── java/com/mycompany/sistemparkir/
    │   │   ├── Launcher.java                  (Jika memakai launcher terpisah)
    │   │   ├── Sistemparkir.java              (Bootstrapper & Wiring Dependency Injection)
    │   │   ├── model/                         (100% BEBAS import javafx.*)
    │   │   │   ├── AreaParkir.java
    │   │   │   ├── DapatAsuransi.java
    │   │   │   ├── DapatVoucher.java
    │   │   │   ├── Kendaraan.java
    │   │   │   ├── KendaraanTidakDitemukanException.java
    │   │   │   ├── Mobil.java
    │   │   │   ├── Motor.java
    │   │   │   ├── Truk.java                  (Jika ada)
    │   │   │   └── TransaksiParkir.java       (Layanan log transaksi .txt)
    │   │   ├── view/
    │   │   │   └── DialogHelper.java          (Komponen UI Alert & Dialog)
    │   │   └── controller/
    │   │       ├── DashboardController.java   (Pengendali Dashboard)
    │   │       └── LoginController.java       (Pengendali Login)
    │   └── resources/fxml/
    │       ├── DashboardParkir.fxml           (View Dashboard)
    │       └── LoginView.fxml                 (View Login)
    └── test/
        └── java/com/mycompany/sistemparkir/test/
            └── ModelTest.java                 (Unit & Integration Test tanpa GUI)
