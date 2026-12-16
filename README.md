# Quỷ Dị Phục Tô – Mod Minecraft Java (Forge 1.20.1)

## 12 con quỷ dị
| Quỷ | Kỹ năng | Hiệu ứng khi đánh trúng |
|---|---|---|
| Nữ Quỷ Áo Đỏ | Lao tới con mồi | Chậm |
| Quỷ Treo Cổ | Kéo người chơi về phía mình | Yếu |
| Quỷ Không Đầu | Lao tới, sát thương rất cao | – |
| Quỷ Đói | Hào quang gây đói (6 ô) | Đói |
| Quỷ Gương | Dịch chuyển ra sau lưng bạn | Mù |
| Quỷ Búp Bê | Nhỏ, nhanh, lao tới | Choáng |
| Quỷ Nước | Kéo người chơi lại gần | Độc |
| Quỷ Cười | Hào quang gây choáng | Choáng |
| Quỷ Bóng | Hào quang Bóng tối | Bóng tối |
| Quỷ Thi Hài | To, 90 máu, lì đòn | Héo (Wither) |
| Quỷ Cổ Trang | Triệu hồi Búp Bê / Quỷ Đói | Đào chậm |
| **Quỷ Vương** (boss) | Triệu hồi quỷ, thanh máu boss, 300 máu | Héo |

Quỷ xuất hiện ban đêm / nơi tối ở Overworld (Quỷ Vương cực hiếm). Có trứng sinh quái cho tất cả trong tab sáng tạo "Quỷ Dị Phục Tô".

## Đạo cụ
- **Quỷ Hạch**: rơi từ quỷ, nguyên liệu chế tạo.
- **Bùa Trấn Quỷ**: chuột phải, gây 12 sát thương phép + làm yếu + đẩy lùi quỷ trong 8 ô (16 lần dùng).
- **Kiếm Trảm Quỷ**: +50% và +4 sát thương lên quỷ.
- **Chuông Nhiếp Hồn**: chuột phải, quỷ trong 32 ô phát sáng.
- **Nhang Trừ Tà**: làm chậm/yếu quỷ quanh bạn, bạn nhận kháng sát thương 15 giây.
- **Âm Dương Nhãn**: nhìn đêm 2 phút + thấy quỷ trong 48 ô.
- **Bùa Hộ Mệnh**: mang trong túi đồ, giảm 50% sát thương từ quỷ (hao độ bền).

## Công thức (không có khung hình – dùng bàn chế tạo, xếp tự do)
- Bùa Trấn Quỷ: 2 Giấy + Quỷ Hạch + Đá đỏ
- Kiếm Trảm Quỷ: Kiếm sắt + 2 Quỷ Hạch
- Chuông Nhiếp Hồn: Chuông + 2 Quỷ Hạch
- Nhang Trừ Tà (x4): 2 Gậy + Quỷ Hạch + Than
- Âm Dương Nhãn: Mắt Ender + 2 Quỷ Hạch
- Bùa Hộ Mệnh: Thỏi vàng + Lapis + 2 Quỷ Hạch

## Cách build ra file .jar
1. Tải **Forge MDK 1.20.1** (bản 47.x) từ https://files.minecraftforge.net rồi giải nén.
2. Xoá thư mục `src` trong MDK, copy thư mục `src` của dự án này vào thay thế.
3. Mở `gradle.properties` của MDK, đặt `mod_id=quydiphucto`, `mod_group_id=com.quydiphucto` (xem `gradle.properties.example`).
4. Cần **JDK 17**. Chạy `gradlew build` (Windows: `gradlew.bat build`).
5. File mod nằm ở `build/libs/*.jar` → bỏ vào thư mục `mods` của Minecraft Forge 1.20.1.
   (Chạy thử trong game: `gradlew runClient`.)
