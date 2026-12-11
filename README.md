# Borya — Bản dịch tiếng Việt

[![Minecraft](https://img.shields.io/badge/Minecraft-1.21.1-3C8D2F?logo=minecraft&logoColor=white)](https://www.minecraft.net)
[![Fabric](https://img.shields.io/badge/loader-Fabric-DBD0B4?logo=fabric)](https://fabricmc.net)
[![NeoForge](https://img.shields.io/badge/loader-NeoForge-F16436)](https://neoforged.net)
[![Forge](https://img.shields.io/badge/loader-Forge-DEA15E)](https://files.minecraftforge.net)
[![Java](https://img.shields.io/badge/Java-21-E76F00?logo=openjdk&logoColor=white)](https://adoptium.net)
[![Version](https://img.shields.io/badge/version-1.5.21-blue)](https://github.com/tonn5698-glitch/mcfriend-remake-translation/releases)
[![Build](https://github.com/tonn5698-glitch/mcfriend-remake-translation/actions/workflows/multiloader-release.yml/badge.svg)](https://github.com/tonn5698-glitch/mcfriend-remake-translation/actions/workflows/multiloader-release.yml)
[![Languages](https://img.shields.io/badge/languages-VI%20%7C%20EN%20%7C%20RU-informational)](#ngôn-ngữ)
[![Status](https://img.shields.io/badge/translation-in%20review-orange)](#trạng-thái-bản-dịch)
[![Telegram](https://img.shields.io/badge/chat-Telegram-26A5E4?logo=telegram&logoColor=white)](https://t.me/+JkIBeXW3-i02MGVi)

Đây là **fork bản dịch tiếng Việt** của mod Borya (mèo đồng hành cho Minecraft).
Mọi thay đổi so với bản gốc tập trung vào: lời thoại, giao diện và menu tiếng Việt,
cách chọn ngôn ngữ trong game, và các sửa lỗi phát sinh khi dịch.

> English: [README.en.md](README.en.md) · Русский: [README.ru.md](README.ru.md)

## Trạng thái bản dịch

| Phần | Trạng thái |
|---|---|
| Lời thoại Borya (`lines_vi/`, 483 file) | ✅ Đã dịch hết, đang được rà soát lại |
| Menu chọn ngôn ngữ (nút `choose` trong menu `K`) | ✅ Bố cục theo mockup, còn kiểm tra trong game |
| Menu R (câu trả lời của Borya) | ✅ Qua `WheelText`, đổi ngôn ngữ ngay khi server đọc config |
| Cửa sổ Borya, tooltip, thông báo chat | ✅ Qua `GuiLanguage` / lang key |
| Nhãn GUI còn lại (một số màn hình Mine/Fight) | ⏳ Đang rà soát |
| Log console, màn hình debug | ➖ Không dịch (chỉ dành cho nhà phát triển) |

Các định danh nội bộ như `лук`, `скелеты`, `тряска` là **khóa lưu tiến độ và âm thanh**,
không hiển thị cho người chơi nên giữ nguyên để không làm mất dữ liệu đã lưu.

## Ngôn ngữ

| Ngôn ngữ | Lời thoại | Giao diện |
|---|---|---|
| Tiếng Việt | `assets/mcfriend/lines_vi/` | ✅ |
| English | `assets/mcfriend/lines_en/` | ✅ |
| Русский | `assets/mcfriend/lines/` (gốc) | ✅ |

Nếu một file lời thoại chưa có bản dịch, mod dùng bản tiếng Nga gốc.

## Cách bật tiếng Việt

- **Trong game:** mở menu `K` (kỹ năng của Borya), bấm nút **choose** (góc dưới phải),
  chọn cờ Việt Nam. Lựa chọn được gửi lên server và áp dụng ngay.
- **Trên server:** chủ server đặt `"language": "vi"` trong `config/mcfriend.json`,
  hoặc dùng lệnh `/mcfriend lang vi` (rồi `/mcfriend lang ru` để quay lại).

## Cài đặt

1. Cài Minecraft 1.21.1 với **Fabric Loader** (≥ 0.16) và **Fabric API**.
2. Tải jar từ trang [Releases](https://github.com/tonn5698-glitch/mcfriend-remake-translation/releases)
   (file `mcfriend-<phiên bản>-vi.jar`).
3. Đặt jar vào `mods/`. **Không** để hai bản mod cùng mod id trong một thư mục.

Bản NeoForge và Forge được tạo bởi workflow `multiloader-release.yml`.

## Cấu hình liên quan đến bản dịch

`config/mcfriend.json` (tạo khi chạy lần đầu):

| Trường | Ý nghĩa |
|---|---|
| `language` | `vi`, `en` hoặc `ru` |
| `boryaAi` | `true` để bật chat AI (mặc định `false`) |
| `url`, `model`, `apiKey` | endpoint kiểu OpenAI do bạn tự cấu hình — không có key nào trong mã nguồn |

## Đóng góp bản dịch

Lời thoại được sinh từ file trung gian để tránh sai cú pháp:

1. Sửa bản nháp trong `translation/new/*.json` (khóa `L<số dòng>` trùng với số dòng trong `lines/*.md`).
2. Chạy `python3 translation/build_vi.py` — script kiểm tra số dòng và tag rồi ghi vào `lines_vi/`.
3. Quy tắc bắt buộc khi dịch:
   - **Không đổi tag** trong `[...]` (ví dụ `[тебе]`, `[взгляд радость]`, `[голос спокойно]`, `[впервые]`).
   - **Không thêm dấu `(`** vào dòng có số: mod bỏ qua dòng đó.
   - Giữ nguyên tiêu đề `# ...` và các dòng chỉ thị (`приоритет`, `взгляд`, `голос`, `группа`).
   - Xưng hô: Borya nói "mình", gọi người chơi là "bạn"; câu viết IN HOA giữ "TÔI".

Chi tiết chung về đóng góp: [docs/CONTRIBUTING.md](docs/CONTRIBUTING.md).

## Đồng bộ với bản gốc

Fork này theo dõi nhánh `master` của [Serj-Kir/mcfriend-remake](https://github.com/Serj-Kir/mcfriend-remake)
(remote `upstream`). Các thay đổi của bản gốc được merge vào, phần bản dịch được giữ lại khi xung đột.

## Build

```bash
./gradlew build
```

Yêu cầu **Java 21**. Jar nằm ở `build/libs/mcfriend-<phiên bản>.jar`.
Build dùng UTF-8 (cần đặt `LANG=C.UTF-8` nếu tên file có chữ không phải ASCII).

## Giấy phép và ghi công

- Mod gốc: **DoNila**. Xem [docs/AUTHOR_PERMISSION.md](docs/AUTHOR_PERMISSION.md): tác giả cho phép dịch và port, không thương mại hóa.
- Bản dịch và các sửa đổi của fork thuộc cộng đồng dịch giả, cùng điều kiện đó.
- Lỗi và góp ý: nhóm Telegram ở trên.
