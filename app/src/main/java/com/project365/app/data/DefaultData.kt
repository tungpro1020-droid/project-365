package com.project365.app.data

import java.time.LocalDate

object DefaultData {

    fun baselineBodyLog(): BodyLogEntry = BodyLogEntry(
        id = "baseline",
        date = LocalDate.now().toString(),
        weightKg = 50.0f,
        heightCm = 165.0f,
        shouldersCm = null,
        waistCm = null,
        notes = "Mốc khởi đầu Project 365 (16 tuổi)"
    )

    val phases = listOf(
        PhaseInfo(1, "Phase 1 • 50→54 kg", 54.0f, "Tạo thặng dư & khung cơ"),
        PhaseInfo(2, "Phase 2 • 54→59 kg", 59.0f, "Mở rộng vai V-Taper"),
        PhaseInfo(3, "Phase 3 • 59→63.5 kg", 63.5f, "Dày cơ & cân đối chân"),
        PhaseInfo(4, "Phase 4 • ~65 kg", 65.0f, "Siết nét thẩm mỹ")
    )

    fun currentPhase(weightKg: Float): PhaseInfo = when {
        weightKg < 54.0f -> phases[0]
        weightKg < 59.0f -> phases[1]
        weightKg < 63.5f -> phases[2]
        else -> phases[3]
    }

    val quotes = listOf(
        "Kỷ luật hôm nay tạo nên cơ thể và sự tự tin của bạn sau 365 ngày.",
        "Không cần phải hoàn hảo mỗi ngày — chỉ cần không đứt chuỗi.",
        "Ăn đủ, ngủ sớm, tập đều. Phép màu nằm ở sự lặp lại nhàm chán.",
        "Mỗi lần bạn muốn bỏ cuộc chính là lúc bạn đang vượt qua phiên bản cũ.",
        "Gân cốt chắc khỏe, vai rộng lưng dày — kiên nhẫn xây từ nền móng.",
        "Ngủ trước 22:30 là buổi tập chiều cao miễn phí hiệu quả nhất.",
        "Đừng chờ có động lực mới hành động. Hành động tạo ra động lực."
    )

    val defaultHabits = listOf(
        // Dinh dưỡng & Tăng cân
        HabitItem("h_cal", "Đủ thặng dư calo (2.550–2.750 kcal)", HabitCategory.NUTRITION),
        HabitItem("h_pro", "Đủ đạm tăng cơ (85–100g+)", HabitCategory.NUTRITION),
        HabitItem("h_dairy", "2 ly sữa hoặc sữa chua (Canxi)", HabitCategory.NUTRITION),
        HabitItem("h_water", "Uống đủ 2.5L+ nước lọc", HabitCategory.NUTRITION),
        // Chiều cao & Phục hồi
        HabitItem("h_sleep", "Ngủ 8.5–9 tiếng (lên giường trước 22:30)", HabitCategory.HEIGHT),
        HabitItem("h_plyo", "Bật nhảy / Bóng rổ / Sprint (2–3 buổi/tuần)", HabitCategory.HEIGHT),
        HabitItem("h_hang", "Đu xà thả lỏng + Cobra/Cat-Cow (5–10p)", HabitCategory.HEIGHT),
        HabitItem("h_sun", "15–20p nắng sáng (Vitamin D)", HabitCategory.HEIGHT),
        HabitItem("h_posture", "Giữ tư thế thẳng lưng & thu cằm gọn", HabitCategory.HEIGHT),
        // Ngoại hình & Skincare
        HabitItem("h_wash", "Rửa mặt + dưỡng ẩm (Sáng & Tối)", HabitCategory.GROOMING),
        HabitItem("h_spf", "Kem chống nắng SPF 30+ khi ra ngoài", HabitCategory.GROOMING),
        HabitItem("h_lip", "Dưỡng môi (Sáng & Tối)", HabitCategory.GROOMING)
    )

    val workouts = listOf(
        WorkoutDay(
            id = "height",
            shortTitle = "⚡ Chiều cao",
            fullTitle = "⚡ Chiều cao (2–3 buổi/tuần)",
            subtitle = "Kích thích xương dài, bật nhảy bùng nổ & giải nén cột sống",
            safetyNote = "Lưu ý an toàn đầu gối: Luôn tiếp đất êm từ mũi chân xuống gót chân, gồng nhẹ core và không khóa cứng gối.",
            exercises = listOf(
                ExerciseItem("ht_1", "Pogo Jumps", "3 × 20s", "Nghỉ 45s"),
                ExerciseItem("ht_2", "Reach / Tuck Jumps", "3 × 8", "Nghỉ 60–90s"),
                ExerciseItem("ht_3", "Short Sprints 30–40m", "4–6 lượt", "Đi bộ nghỉ 1–2p"),
                ExerciseItem("ht_4", "Dead Hangs (Đu xà)", "3 × 30–45s", "Tập mỗi ngày"),
                ExerciseItem("ht_5", "Cobra Stretch & Cat-Cow", "2 × 45s", "Tập mỗi ngày")
            )
        ),
        WorkoutDay(
            id = "day1",
            shortTitle = "Ngày 1",
            fullTitle = "Ngày 1 — Thân trên A (Độ rộng V-Taper)",
            subtitle = "Tập trung lưng rộng, vai ngang và ngực trên",
            exercises = listOf(
                ExerciseItem("d1_1", "Pull-Ups (Hít xà đơn)", "4 × 6–10"),
                ExerciseItem("d1_2", "Incline Push-Ups / Press", "4 × 8–12"),
                ExerciseItem("d1_3", "Lateral Raises (Nâng vai ngang)", "4 × 12–15"),
                ExerciseItem("d1_4", "Overhead Tricep Extensions", "3 × 10–12"),
                ExerciseItem("d1_5", "Dead Hangs (Đu xà)", "3 × 30–45s")
            )
        ),
        WorkoutDay(
            id = "day2",
            shortTitle = "Ngày 2",
            fullTitle = "Ngày 2 — Chân & Core",
            subtitle = "Sức mạnh chân đơn, bắp chuối và cơ bụng dưới",
            exercises = listOf(
                ExerciseItem("d2_1", "Bulgarian Split Squats", "3–4 × 8–10 / chân"),
                ExerciseItem("d2_2", "Romanian Deadlifts", "3 × 10–12"),
                ExerciseItem("d2_3", "Standing Calf Raises", "4 × 15–20"),
                ExerciseItem("d2_4", "Hanging Leg Raises", "3 × 10–15")
            )
        ),
        WorkoutDay(
            id = "day3",
            shortTitle = "Ngày 3",
            fullTitle = "Ngày 3 — Taekwondo & Ép dẻo",
            subtitle = "Kỹ thuật đá, linh hoạt hông và chỉnh tư thế cổ vai",
            exercises = listOf(
                ExerciseItem("d3_1", "Taekwondo drills", "60–90 phút"),
                ExerciseItem("d3_2", "Splits / Hip mobility", "20 phút"),
                ExerciseItem("d3_3", "Chin Tucks & Thoracic Extensions", "2 × 12")
            )
        ),
        WorkoutDay(
            id = "day4",
            shortTitle = "Ngày 4",
            fullTitle = "Ngày 4 — Thân trên B (Độ dày & Gân)",
            subtitle = "Độ dày lưng, sức bền gân cổ tay và lực nắm",
            exercises = listOf(
                ExerciseItem("d4_1", "Inverted / Barbell Rows", "4 × 8–12"),
                ExerciseItem("d4_2", "Parallel Bar Dips", "3–4 × 8–12"),
                ExerciseItem("d4_3", "Face Pulls", "3 × 15"),
                ExerciseItem("d4_4", "Bicep Curls", "3 × 10–12"),
                ExerciseItem("d4_5", "Wrist / Tendon & Grip conditioning", "10–15 phút")
            )
        ),
        WorkoutDay(
            id = "day5",
            shortTitle = "Ngày 5",
            fullTitle = "Ngày 5 — Chân & Bụng",
            subtitle = "Tổng lực thân dưới và cơ trọng tâm ổn định",
            exercises = listOf(
                ExerciseItem("d5_1", "Goblet / Barbell Squats", "4 × 8–12"),
                ExerciseItem("d5_2", "Walking Lunges", "3 × 10 / chân"),
                ExerciseItem("d5_3", "Glute Bridges / Nordic Holds", "3 × 10–12"),
                ExerciseItem("d5_4", "Ab-Wheel / Weighted Crunches", "3 × 12–15")
            )
        ),
        WorkoutDay(
            id = "weekend",
            shortTitle = "Cuối tuần",
            fullTitle = "Cuối tuần — Phục hồi chủ động",
            subtitle = "Bóng rổ nhẹ, cân buổi sáng và ngủ đủ 9 tiếng",
            exercises = listOf(
                ExerciseItem("wk_1", "Bóng rổ nhẹ / Đạp xe (tùy chọn)", "30–45 phút"),
                ExerciseItem("wk_2", "Cân nặng buổi sáng hàng tuần", "1 lần"),
                ExerciseItem("wk_3", "Nghỉ ngơi đầy đủ & ngủ 9 tiếng", "Ưu tiên số 1")
            )
        )
    )
}
