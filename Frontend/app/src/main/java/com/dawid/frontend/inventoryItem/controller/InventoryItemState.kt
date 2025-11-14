package com.dawid.frontend.inventoryItem.controller

data class InventoryItemState(
    val data: List<InventoryItem> = listOf(
        InventoryItem("1","Organiczne Mleko Pełne", "15 szt.", "Główny",
            "https://lh3.googleusercontent.com/aida-public/AB6AXuAb_qqyrs9MWFm2Fv5QOJQp1bXwD9W7d71sBhzrPzET11Wq0yPDEqxmLrbxmmYf7IWabv79KX2GG6DLNmgu0B7NyR4_ZkoHvjCSSCIv7NVg1-S-WFZC1n-zip62TPexF2-JItrSTrxV2in8ot4WA96XzAqOrIR_rKLvOGEWCIminb_TSE5FT4stOKFFZyU5RTfTJ-deQB3-zfAr-o4XQRFwMtOWQQLf3_XXSgLAGygvKrznusmikCfRpgkW8yM0Qsd9Q2dnJkg5SlAQ"),
        InventoryItem("2","Mąka Pszenna Typ 500", "25 kg", "Główny",
            "https://lh3.googleusercontent.com/aida-public/AB6AXuBPW4D4zN32nMwF2vx7_nBzm2pifp4t3Tu1pv7VSgFlQOEuLeSiOY4L575eLorD10mdJUqKzzoA42BwAWTH67Zt1-AHc0zgm3XbwwPqrEvqdNgO0B1_xB6u_7FNXzuUygpXGTesEzKi5SyeMx61Fs252PZEjQOJZIyuFo2Q5-Nefhz6ZtwOaFtxgos9TdHzXiaHVTjBtbK_NikPmKQX5U7xmK7cuHSFfzbneJ99XpSTqx7ra0Nh3lUSx1e077iEtmR5q3jfEFTEsan0"),
        InventoryItem("3","Woda Mineralna Niegazowana", "100 szt.", "W wielu magazynach",
            "https://lh3.googleusercontent.com/aida-public/AB6AXuDme_9KrHhgzo7Ylu5lkgucq8aG1ISKL-EeTLgEekpUZ7nrqHMlojL2AOku0J3f2w4P8w1gjsvOHSjjyXDgKy7_RrFN-2_OJF0BUlACA4QvY-JnZab_VtuCqUOpP4sK6dafnwfELT_D0hRR92qbRL28dXLWoi7n9ynumiC_IZr96eVsIb1VuWCgOGaXI9twkALBSHMih1tdrhz1o7ZedGQS_LuGnWv6TedyUgr486eKz19pS7Cl-EhXA_9MP9zkhfRqw1qe7ln5O_Lg"),
        InventoryItem("4","Chleb Pełnoziarnisty", "30 szt.", "Lokalny",
            "https://lh3.googleusercontent.com/aida-public/AB6AXuBtM42VdobFtKpRlwuPZxE1NWKUVFUQHDCnWNVeEoWW1Rf0nAatJ7K6Vevya28vb4T4L8Szs2ZbhW7rBqEvOp4ji-zH3LfdBERiB71_4q6fkyeWDVvPT7eILcLaASWLJM5gBeOBZx31LfCC7qUQZLFAAcowDnNthqWbf8vL0btfrr6NA1Wgd72WchgSkkrF7k_LnlNScBV1_1dehvFSj4C6Tt8c4UaYPTvIwnD__25cBNrjr6ZNuem3_PICRmjdLPjOwNvSGuVT3liQ"),
        InventoryItem("5","Jajka z Wolnego Wybiegu", "50 opak.", "Główny",
            "https://lh3.googleusercontent.com/aida-public/AB6AXuAAJn8QxuzrZyfGavf5gvtGAKDwHIiucNzmoYCZEYs4t3BwQyyDBNfUOsncQo3IhvkBcTqhot8cVgNlIxAXhbV26ZRMj2wkfdUHa_5Om11OEh6gfOhy4IqNY_pRnalyh71kiDx1YeZYYFNYPEMb9UB9m0YCMp9V2KKjbHJMrkD9axLicPrtIUHCS4imlVs_OtfHCR-r5TBiOaQrcFRoqUAxCJbK3Av52FyDH37A_4QET46PgjtRExlCf_G8Pk8_C04kVc7o5Dtw_6kk")
    ),
    val isEmpty: Boolean = true
)
