https://github.com/user-attachments/assets/ac499329-61bc-4525-8dd3-3938fce4cd9b

<div align="center">

<img src="../banner.png" alt="Glass Pro Launcher 아이콘" width="360">

# Glass Pro Launcher

### Android TV / Fire TV에서 Apple TV 같은 느낌을.

Fire TV와 Android TV를 위한 Apple TV 스타일의 깔끔한 홈 화면입니다.
광고 없이, 복잡함 없이, 컴퓨터도 필요 없습니다.

[English](../../README.md) · [繁體中文](README.zh-TW.md) · [简体中文](README.zh-CN.md) · [Bahasa Indonesia](README.id.md) · [Čeština](README.cs.md) · [Deutsch](README.de.md) · [Español](README.es.md) · [Français](README.fr.md) · [Italiano](README.it.md) · [Nederlands](README.nl.md) · [Polski](README.pl.md) · [Português (Brasil)](README.pt-BR.md) · [Tiếng Việt](README.vi.md) · [Türkçe](README.tr.md) · [Русский](README.ru.md) · [Українська](README.uk.md) · [हिन्दी](README.hi.md) · [ไทย](README.th.md) · [日本語](README.ja.md) · **한국어**

</div>

## 특징

### 💻 모든 설정을 컴퓨터 없이

**Android 7부터 최신 Android TV·Google TV·Fire TV까지** 지원합니다. TV나 휴대폰에서 바로 권한을 설정하고 ADB 명령을 실행하세요:

- **직접 연결:** 포트 5555를 사용합니다. 로컬 VPN은 TV 자체에 연결하기 위해 잠깐만 열렸다가 자동으로 닫힙니다.
- **페어링 코드 연결:** 무선 디버깅의 6자리 숫자를 사용합니다(Android 11 이상). 암호화된 TLS로 연결하며 VPN이 필요 없습니다.
- **연결이 계속 유지되지 않습니다:** Glass Pro Launcher는 설정할 때나 직접 명령을 실행할 때만 ADB를 사용하고, 끝나면 연결을 끊습니다. 설정 후에는 디버깅을 꺼도 홈 버튼이 계속 작동합니다.
- **초록 불:** **설정 › ADB Shell**에 초록 불 🟢이 켜지면 완료입니다.
- **홈 버튼:** Android 13 이상에서는 업데이트 후 꺼질 수 있습니다. 페어링 코드로 설정한 TV는 자동으로 복구하거나 **지금 해결**을 표시합니다.

설정에 실패하면 [컴퓨터로 권한을 설정](../../README.md#get-it)할 수 있습니다.

<p align="center"><img src="../setup-6.0.jpg" alt="TV와 휴대폰에서의 다섯 단계 설정" width="720"></p>

1. <sub>언어 선택</sub>
2. <sub>연결 방법 선택</sub>
3. <sub>QR 코드 스캔</sub>
4. <sub>휴대폰에서 권한 설정</sub>
5. <sub>초록불이 켜지면 완료</sub>

### 🪶 단 920 KB

휴대폰 사진 한 장보다 작은 경우가 대부분입니다. 금방 내려받고 TV 저장 공간도 거의 차지하지 않습니다. 오픈 소스, 추적 없음, 광고 없음.

### 🧩 나만의 위젯 만들기

버스 도착 시간, 주가, 날씨처럼 보고 싶은 것을 적으세요. 어떤 AI든 위젯을 만들어 주고, 홈 화면의 숫자는 계속 업데이트됩니다.

<p align="center"><img src="../widgets-6.0.jpg" alt="Dock 위의 위젯: 남은 RAM, 다음 공휴일, 미국 달러, 날씨" width="640"></p>

1. 휴대폰 페이지에서 **더보기 › 나만의 위젯 만들기**를 열고 보고 싶은 것을 적습니다.
2. **프롬프트 복사**를 누르고 원하는 AI의 대화에 붙여넣습니다. API KEY는 필요 없습니다.
3. 답변을 다시 붙여넣고, 미리보기를 확인한 뒤 TV에 추가합니다.

<p align="center"><img src="../make-widget-6.0.jpg" alt="나만의 위젯 만들기" width="640"></p>

**무엇을 놓아 볼까요?** 공개된 데이터만 있으면 TV에 표시할 수 있습니다. 원하는 것을 편하게 말해 보세요:

- 다음 로켓 발사 세 건
- 지금 오로라가 얼마나 강한지 게이지로
- 우주 정거장이 지금 얼마나 빨리 나는지
- 원/달러 환율과 한 달 동안의 추이
- 다음 공휴일까지 며칠 남았는지
- 내가 좋아하는 게임을 지금 몇 명이 하고 있는지
- 전 세계 최신 지진

<p align="center"><img src="../widgets-space-6.0.jpg" alt="우주 위젯: 로켓 발사, 우주 정거장, 오로라" width="640"></p>

<p align="center"><img src="../widgets-world-6.0.jpg" alt="Dock 위의 위젯: 밴프의 기온, 최신 지진, 한 달 동안의 비트코인" width="640"></p>

위젯은 Dock 바로 위에 놓이며 자리는 네 칸입니다(간단한 시계와 작은 Dock에서는 세 칸). 정사각형은 한 칸, 가로형은 두 칸을 차지합니다. 모양, 순서, 높이는 휴대폰 페이지에서 고르며, 높이를 낮추면 내용이 자동으로 다시 배치되고 작아집니다. 간단한 시계에서는 시계가 있는 쪽부터 놓입니다. 메뉴를 열면 사라지고, Dock이 사라지면 그 자리로 내려옵니다. 위젯을 놓으면 선택한 앱의 이름은 표시되지 않습니다. 휴대폰 페이지에서 위젯이 Dock과 함께 사라지게 하거나, Dock이 사라졌을 때만 표시되게 할 수 있습니다.

**TV 자체 정보:** 남은 RAM, 남은 저장 공간, 켜진 시간을 고리, 계기, 블록, 물, 숫자로 보여 주는 위젯이 열 가지 있습니다. 같은 페이지에서 **TV 상태**를 열고 하나를 누르면 추가됩니다. 목록은 열 때만 GitHub에서 가져오며, TV의 정보는 밖으로 나가지 않습니다. 이 정보로 AI에게 다른 위젯을 만들어 달라고 할 수도 있습니다.

<p align="center"><img src="../widgets-tv-6.0.jpg" alt="남은 저장 공간과 RAM을 물, 막대, 게이지, 블록으로 표시" width="640"></p>

데이터는 TV가 공개된 출처에서 직접 가져오며, AI는 위젯을 만들 때만 필요합니다. 로그인이 필요한 데이터는 표시할 수 없습니다.

### ✨ Apple TV처럼 깔끔하게

큼직한 유리 타일, 조용한 Dock과 시계. 광고도 추천 줄도 없습니다. 아래를 누르면 모든 앱이 깔끔하게 정렬됩니다.

<p align="center"><img src="../home-5.2.jpg" alt="홈 화면: 큰 시계, 둥근 버튼, 유리 Dock" width="368"> <img src="../all-apps-5.2.jpg" alt="Dock 아래에 정렬된 모든 앱" width="368"></p>

### 🎬 내 동영상을 배경으로

휴대폰에서 사진이나 짧은 동영상(최대 4K)을 보내면 홈 화면 배경이 됩니다. 동영상은 먼저 TV에서 시험 재생해 부드럽게 재생되는 것만 사용합니다.

리모컨을 잠시 놓아두면 Dock이 사라지고 시계와 동영상만 남습니다. 아무 버튼이나 누르면 돌아옵니다.

<p align="center"><img src="../live-background-5.4.webp" alt="동영상 배경: Dock과 버튼이 사라져 시계만 남음" width="640"></p>

### 🪟 진짜 유리

- **반투명 유리**는 동영상을 실시간으로 흐리게 하고, **투명**은 배경을 그대로 비추며, **기본**은 가장 단순합니다.
- **간단히**는 시간을 작은 유리 캡슐에 담아 왼쪽이나 오른쪽에 둡니다. 위로 가면 버튼이 톡 튀어나오고, 음악이 나오면 늘어나 곡명을 보여 줍니다.
- 메뉴와 포커스 테두리는 움직일 때마다 살짝 튕깁니다.

아래 사진은 위에서부터 기본, 반투명, 투명 유리입니다. 테두리가 빛을 받고, 부드러운 그림자로 깊이가 생기며, 가장자리는 진짜 유리처럼 뒤를 굴절시킵니다. 화면 효과를 '품질'로 두면 모두 볼 수 있습니다.

<p align="center"><img src="../glass-5.2.jpg" alt="기본, 반투명, 투명 유리 Dock" width="640"></p>

<p align="center"><img src="../glass-menus-5.2.jpg" alt="반투명 유리의 앱 메뉴와 네트워크 상태" width="640"></p>

### 📱 휴대폰으로 설정

TV의 **QR** 버튼을 휴대폰으로 스캔하면:

- 배경, 유리, Dock, 아이콘 변경
- 앱을 끌어서 순서 변경(Dock에 넣고 빼기도)
- 직접 연결이나 페어링 코드로 권한 설정
- HDMI 입력에 이름을 붙이고 쓰지 않는 입력 숨기기
- 설정을 백업하고 다른 TV에서 복원

모두 집 네트워크 안에서만 이루어집니다.

**ADB Shell** · *이 휴대폰이 명령을 실행하도록 허용할까요?* 휴대폰이 연결될 때마다 한 번만 묻습니다. 본인의 휴대폰만 허용하세요.

<p align="center"><img src="../phone-tabs-6.0.jpg" alt="휴대폰 페이지의 모든 탭" width="720"></p>

### 📦 휴대폰으로 앱 설치·업데이트

- **APK 보내기**: 휴대폰에서 .apk, .apks, .xapk 파일을 고르면 TV에 설치됩니다. Downloader도 USB도 필요 없습니다.
- **GitHub 구독**: 앱을 GitHub 페이지에 연결하면 스스로 업데이트하지 못하는 앱도 늘 최신으로 유지됩니다.

<p align="center"><img src="../phone-more-5.2.jpg" alt="휴대폰 페이지의 APK 보내기와 GitHub 구독" width="320"></p>

### 🎮 홈 화면에서 바로 HDMI 입력으로

TV에 연결한 게임기나 셋톱박스로 홈 화면에서 바로 전환하고, **뒤로** 또는 **홈** 버튼으로 바로 돌아옵니다.

휴대폰 페이지의 **더보기 › HDMI 입력**에서 Wi-Fi, 블루투스, 바로가기 중 어느 버튼을 대신할지 고르고, 입력마다 이름을 바꾸거나 숨길 수 있습니다.

HDMI 단자가 있고 다른 앱의 표시를 허용하는 TV용이며, HDMI 입력이 없는 박스와 스틱에는 나타나지 않습니다.

<p align="center"><img src="../hdmi-5.2.jpg" alt="홈 화면의 HDMI 메뉴, 첫 번째 입력 이름은 Nintendo Switch" width="480"> <img src="../phone-inputs-5.2.jpg" alt="휴대폰 페이지에서 HDMI 입력 이름 바꾸기와 숨기기" width="160"></p>

### 🎨 내 마음대로

앱에서 메뉴를 누르거나 **OK를 길게 누르면** **이동**, **숨기기**, **이름 바꾸기**, 나만의 **아이콘** 지정을 할 수 있습니다. 가끔 쓰는 앱은 🔗 버튼 뒤의 **바로가기**에 넣으세요.

<p align="center"><img src="../app-menu-5.2.jpg" alt="앱 바로 옆에 열리는 메뉴: 앱 정보, 이동, 숨기기, 이름 바꾸기 등" width="640"></p>

### 🎏 화면 보호기 열 가지

잉어 연못, 흐르는 색채, 3D 파이프, 디지털 비, 해 질 녘의 새, 물결, 별을 잇는 선, 불꽃놀이, 플립 시계, 바다의 석양. **설정 › 화면 보호기**나 휴대폰에서 고르고 시작 시간을 정하세요. Android 14 이상에서는 TV의 기본 화면 보호기가 됩니다.

<p align="center"><img src="../screensavers-6.0.jpg" alt="화면 보호기 열 가지" width="720"></p>

고른 화면 보호기는 한 번만 내려받으면 오프라인에서도 작동합니다. TV에는 고른 것 하나만 남고, 휴대폰 페이지의 **이 TV에서 삭제**를 누르면 완전히 지워집니다. 처음에 설정된 잉어 연못은 사는 곳의 실제 하늘을 따라 바뀝니다: 맑음, 노을, 안개, 비, 밤.

**직접 만들 수도 있습니다:** 휴대폰 페이지에서 **핵심 기능 › 나만의 화면 보호기 만들기**를 열고 보고 싶은 화면을 적으세요. 프롬프트를 원하는 AI의 대화에 붙여넣고 답변을 다시 붙여넣으면 TV에서 미리 볼 수 있습니다. 오류가 있거나 매끄럽지 않으면 AI에게 다시 보낼 글을 페이지가 알려 줍니다. 다른 화면 보호기를 골라도 직접 만든 것은 TV에 남으며, 네트워크에는 연결할 수 없습니다. **더보기 › 백업**은 이것과 위젯을 같은 파일에 함께 저장합니다.

<p align="center"><img src="../make-screensaver-6.0.jpg" alt="나만의 화면 보호기 만들기" width="640"></p>

**이 세 가지는 각각 한 문장에서 시작했습니다:** 눈 덮인 호수 위의 오로라, 옛 마을 위로 떠오르는 풍등, 깊은 바다에서 빛나는 해파리. AI가 앱의 프롬프트로 만들었고, TV에서 그대로 실행됩니다.

<p align="center"><img src="../screensavers-own-6.0.jpg" alt="AI가 만든 화면 보호기 세 가지: 오로라, 풍등, 해파리" width="640"></p>

### 🧹 기본 설치 앱 사용 중지

휴대폰 페이지에서 **핵심 기능 › ADB Shell › 기본 설치 앱 사용 중지**를 열고, 쓰지 않는 앱을 선택한 다음 TV에서 **허용**을 누르세요. 삭제되지 않습니다. 앱이 사용 중지될 뿐이며, 언제든지 하나씩 또는 모두 복원할 수 있습니다.

Glass Pro Launcher를 제거하기 전에 **모두 복원**을 누르세요. TV 시스템에서 사용 중지를 허용하지 않는 앱도 있습니다. 목록 출처는 Gathin23의 [cleanyourtv](https://github.com/Gathin23/cleanyourtv)입니다.

### 🌏 20개 언어

English, 繁體中文, 简体中文, Bahasa Indonesia, Čeština, Deutsch, Español, Français, Italiano, Nederlands, Polski, Português (Brasil), Tiếng Việt, Türkçe, Русский, Українська, हिन्दी, ไทย, 日本語, 한국어. TV 언어 설정과 상관없이 고를 수 있습니다.

<p align="center"><img src="../language-5.2.jpg" alt="언어 메뉴" width="640"></p>

### 그 밖에

- 🎵 상단에 **재생 중인 곡** (긴 제목은 한 번 스크롤해 전부 표시, 홈 화면에서 리모컨의 되감기 / 빨리감기로 이전·다음 곡).
- 📶 **Wi-Fi, 이더넷, 블루투스** 상태를 한눈에.
- 🏠 **홈 버튼**을 누르면 언제나 Glass Pro Launcher Dock의 첫 번째 앱으로(Fire OS 6에서도).
- 🆕 업데이트할 때마다 **업데이트 내용** 표시(건너뛴 업데이트 요약 포함).
- ⬆️ GitHub에서 **자동 업데이트**.
- 🛡️ 설정에 문제가 생겨도 **안전한 모습**으로 시작.

## 🔐 처음 실행할 때: Glass Pro Launcher가 요청하는 권한

Glass Pro Launcher를 응원해 주셔서 감사합니다!

**설정 방법은 두 가지** (처음 실행할 때 창에서 단계별로 안내합니다)

- **직접 연결** (Fire TV 또는 포트 5555가 열린 Android TV): **ADB 디버깅**을 켜고 "직접 연결"을 선택하면 다음 두 가지 안내가 나타납니다:
  1. **연결 요청(VPN):** 한 번만 사용하며, TV 자체의 ADB에 연결하기 위한 것입니다. 어떤 서버도 거치지 않고, 설정이 끝나면 자동으로 닫힙니다.
  2. **"USB 디버깅을 허용하시겠습니까?":** "항상 허용"을 체크한 뒤 "확인"을 누르세요.
- **페어링 코드 연결** (Google TV 또는 "페어링 코드로 기기 페어링"이 있는 TV): **무선 디버깅**을 켜고 "페어링 코드 연결"을 선택한 뒤, 휴대폰으로 QR 코드를 스캔해 6자리 숫자를 입력하세요. VPN 요청은 뜨지 않습니다.

**켜지는 권한** (모두 TV에서 진행되며 컴퓨터가 필요 없습니다)

- `WRITE_SECURE_SETTINGS`: 홈 버튼 서비스를 켜진 상태로 유지
- `ACCESS_FINE_LOCATION`: Wi-Fi 이름 읽기 (위치는 읽지 않습니다)
- `READ_EXTERNAL_STORAGE` / `READ_MEDIA_IMAGES` (Android 13+): "아이콘 변경"에서 사진 선택
- `REQUEST_INSTALL_PACKAGES`: 앱에서 바로 업데이트 설치
- 알림 접근: "재생 중"에 곡 정보를 표시하고 재생 제어
- 접근성 서비스: 홈 버튼으로 Glass Pro Launcher로 돌아가고, 사용하지 않는 시간을 감지해 화면 보호기 표시
- `BLUETOOTH_CONNECT` (Android 12 이상): 블루투스 버튼에 켜짐 / 꺼짐 표시
- `ACCESS_RESTRICTED_SETTINGS` (Android 13 이상): 사이드로드된 앱에서도 홈 버튼 서비스가 켜진 상태로 유지되도록 허용 (Google TV는 수동 "제한된 설정 허용" 옵션을 숨기는 경우가 많음)
- `GET_USAGE_STATS`, `SYSTEM_ALERT_WINDOW`, `DUMP` (Fire OS 6만): Fire OS 6은 홈 버튼 서비스를 지원하지 않아 이 권한들로 대신하며, 화면 보호기를 위해 사용하지 않는 시간을 감지

**ADB Shell의 초록 불**

설정 완료 후 설정 › ADB Shell에 초록 불이 표시됩니다. 서비스를 끄거나 큰 OS 업데이트·재설치 후에는 빨간 불이 되며, 설정 › ADB Shell에서 다시 설정하거나 휴대폰 페이지의 페어링 코드로 다시 연결하면 복구됩니다. 노란 불은 권한은 있지만 홈 버튼 서비스가 실행되지 않는다는 뜻입니다. 같은 화면에서 ‘홈 버튼 서비스 다시 시작’을 선택하세요.

## 설치

1. **TV에서:** 설정 › My Fire TV › 정보에서 이름을 7번 클릭합니다. 개발자 옵션에서 **ADB 디버깅**과
   Downloader의 **출처를 알 수 없는 앱 설치**를 켭니다.
   Google TV / Android TV: 설정 › 시스템 › 정보의 **Android TV OS 빌드**에서 확인 버튼을 7번 누릅니다.
2. **APK 설치:** 앱스토어에서 **Downloader**를 설치하고 코드 **7175518** 또는 다음 주소를 입력합니다.

   ```
   https://github.com/kennethlo321/glass-pro-launcher/releases/latest/download/GlassProLauncher.apk
   ```

3. **Glass Pro Launcher를 열고** 위 설명대로 **직접 연결** 또는 **페어링 코드 연결**을 선택하세요. 끝입니다. 홈 버튼을 누르세요.

새 버전은 TV의 **설정 › 업데이트**에서 설치할 수 있습니다. 업데이트는 하나씩 설치되며, 설치 중에는 홈 화면에 표시됩니다. 직접 빌드하거나 컴퓨터로 권한을 설정하는 방법은 [영어 버전](../../README.md#get-it)을 참고하세요.

## ☕ Glass Pro Launcher 후원하기

Glass Pro Launcher는 무료이며 광고도 추적도 없습니다. 제 시간을 들여 만들고 있습니다. 마음에 드셨다면 커피 한 잔이 앞으로의 개선에 큰 힘이 됩니다. 감사합니다!

<a href="https://buymeacoffee.com/kennethlo1w"><img src="https://cdn.buymeacoffee.com/buttons/v2/default-yellow.png" alt="Buy Me a Coffee" height="50"></a>

## 같은 개발자의 다른 앱

<table>
<tr>
<td width="112"><a href="https://github.com/kennethlo321/bv-pro"><img src="https://raw.githubusercontent.com/kennethlo321/suboverlay/main/docs/icons/bv-pro.png" alt="BV Pro" width="88"></a></td>
<td><a href="https://github.com/kennethlo321/bv-pro"><b>BV Pro</b></a><br>같은 유리 디자인의 Android TV Bilibili 클라이언트.</td>
</tr>
<tr>
<td width="112"><a href="https://github.com/kennethlo321/suboverlay"><img src="https://raw.githubusercontent.com/kennethlo321/suboverlay/main/docs/icons/suboverlay.png" alt="SubOverlay" width="88"></a></td>
<td><a href="https://github.com/kennethlo321/suboverlay"><b>SubOverlay</b></a><br>Android 휴대전화, 태블릿, TV(Fire TV 포함)용 무지연 이중 플로팅 자막 도우미.</td>
</tr>
</table>

## 크레딧

Glass Pro Launcher는 다음 오픈 소스 프로젝트를 바탕으로 만들었습니다. 자세한 내용은 [영어 버전](../../README.md#credits-and-licences)을 참고하세요.
[Glass TV](https://github.com/R4maa/glass-tv-launcher)(R4maa),
[Fire TV Glass](https://github.com/ivantrj/firetv-glass-launcher)(ivantrj),
[nagomi](https://github.com/msk1039/nagomi)(잉어 연못, 비상업적 용도만),
[WebGL-Fluid-Simulation](https://github.com/PavelDoGreat/WebGL-Fluid-Simulation),
[pipes](https://github.com/1j01/pipes),
[matrix](https://github.com/Rezmason/matrix),
[vanta](https://github.com/tengbao/vanta),
[particles.js](https://github.com/VincentGarreau/particles.js),
[fireworks-js](https://github.com/crashmax-dev/fireworks-js),
[FlipClock](https://github.com/objectivehtml/FlipClock),
[three.js](https://github.com/mrdoob/three.js)(다른 아홉 가지 화면 보호기),
[Stickman](https://github.com/MohamedNofal/stickman)(컴퓨터 없는 adb).

Kenneth와 Anthropic의 <b><a href="https://claude.com/claude-code">Claude Code</a></b>가 함께 만들었습니다.

<div align="center">
<br>
<sub>Apple, Amazon, Google과 관련이 없습니다. Apple TV, Fire TV, Google TV, Android TV는 각 소유자의 상표입니다.</sub>
</div>
