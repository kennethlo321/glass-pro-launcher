<div align="center">

<img src="docs/banner.png" alt="Glass Pro Launcher 아이콘" width="360">

# Glass Pro Launcher

### Fire TV에서 Apple TV 같은 느낌을.

Fire TV와 Android TV를 위한 Apple TV 스타일의 깔끔한 홈 화면입니다.
광고 없이, 복잡함 없이, 컴퓨터도 필요 없습니다.

[English](README.md) · [繁體中文](README.zh-TW.md) · [简体中文](README.zh-CN.md) · [日本語](README.ja.md) · **한국어** · [Français](README.fr.md)

<br>

<img src="docs/home.jpg" alt="Glass Pro Launcher 홈 화면" width="900">

</div>

## 특징

<table>
  <tr>
    <td width="50%" valign="top">
      <h3>✨ Apple TV 스타일, 깔끔하게</h3>
      유리 느낌의 큰 타일, Dock, 시계뿐입니다. 추천 콘텐츠도 광고도 없습니다. 아래로 스크롤하면 모든 앱이 깔끔하게 정렬되어 있습니다.
    </td>
    <td width="50%" valign="top"><img src="docs/all-apps.jpg" alt="모든 앱"></td>
  </tr>
  <tr>
    <td valign="top">
      <h3>💻 컴퓨터도 adb도 필요 없음</h3>
      Glass Pro Launcher가 TV에서 직접 권한을 설정합니다. <b>항상 허용</b>을 한 번만 체크하면 끝입니다.
      <b>설정 › ADB Shell</b>에 초록 점이 표시되고, TV에서 바로 adb 명령도 실행할 수 있습니다.
      <br><br>
      🟢 <b>초록:</b> 모두 설정됨 (홈 버튼, 재생 중 표시, 설정 권한).<br>
      🔴 <b>빨강:</b> 권한이 부족합니다 (재설치 후 등). <b>ADB Shell › 권한 다시 설정</b>을 여세요.<br>
      <sub>점 색깔은 설정을 열 때마다 확인합니다.</sub>
      <br><br>
      <sub>설정하는 동안에만 VPN을 잠시 켭니다 (TV 자체의 adb에 연결하기 위한 것으로, 데이터는 TV 밖으로 나가지 않습니다). 끝나면 바로 꺼집니다.</sub>
    </td>
    <td valign="top"><img src="docs/settings.jpg" alt="ADB Shell 옆에 초록 점이 있는 설정 메뉴"></td>
  </tr>
  <tr>
    <td valign="top">
      <h3>🎵 재생 중</h3>
      재생 중인 곡과 앨범 아트를 상단 바에 표시합니다. OK로 해당 앱을 열고, Menu로 재생·일시정지합니다. 재생 중이 아닐 때는 표시되지 않습니다.
    </td>
    <td valign="top"><img src="docs/now-playing.jpg" alt="재생 중"></td>
  </tr>
  <tr>
    <td valign="top">
      <h3>📶 네트워크와 블루투스 상태</h3>
      Wi-Fi 또는 블루투스 버튼에 0.5초 머무르면 표시됩니다. Wi-Fi는 네트워크 이름, 주파수 대역, Wi-Fi 규격, 신호(예: <i>5 GHz | Wi-Fi 6 | 신호 80%</i>)를 보여 주고, 유선 LAN과 오프라인도 표시합니다. 블루투스는 페어링된 기기를 보여 줍니다: 🟢 연결됨, 🔴 연결 안 됨. 포커스를 옮기면 사라지고, OK는 지금처럼 TV 설정을 엽니다.
    </td>
    <td valign="top"><img src="docs/status.jpg" alt="상단 바 버튼 아래에 표시되는 유선 LAN과 블루투스 상태"></td>
  </tr>
  <tr>
    <td valign="top">
      <h3>🙈 어떤 앱이든 숨기기</h3>
      쓰지 않는 기본 앱은 Menu(또는 OK 길게 누르기)에서 <b>숨기기</b>를 고르세요. 설정 › 숨긴 앱에서 되돌릴 수 있습니다.
    </td>
    <td valign="top"><img src="docs/app-menu.jpg" alt="앱 메뉴"></td>
  </tr>
  <tr>
    <td valign="top">
      <h3>↔️ 원하는 순서로</h3>
      <b>이동</b>으로 앱을 Dock이나 그 아래 원하는 위치로 옮길 수 있습니다.
    </td>
    <td valign="top"><img src="docs/move.jpg" alt="앱 이동"></td>
  </tr>
  <tr>
    <td valign="top">
      <h3>🎨 이름과 아이콘을 마음대로</h3>
      어떤 앱이든 <b>이름 바꾸기</b>가 가능하고, 다운로드 폴더의 이미지를 아이콘으로 쓸 수 있습니다.
    </td>
    <td valign="top"><img src="docs/customize.jpg" alt="이름 바꾸기, 아이콘 변경"></td>
  </tr>
  <tr>
    <td valign="top">
      <h3>🔗 바로가기</h3>
      홈 화면에 두기는 싫지만 가끔 쓰는 앱은 <b>바로가기</b>에 추가하고 숨기세요. 상단 바의 🔗 버튼으로 열 수 있습니다.
    </td>
    <td valign="top"><img src="docs/shortcuts.jpg" alt="바로가기 메뉴"></td>
  </tr>
  <tr>
    <td valign="top">
      <h3>🌏 11개 언어</h3>
      한국어를 포함한 11개 언어. TV 시스템 언어와 상관없이 설정 › 언어에서 고를 수 있습니다.
    </td>
    <td valign="top"><img src="docs/language.jpg" alt="언어 메뉴"></td>
  </tr>
  <tr>
    <td valign="top">
      <h3>🎏 잉어 연못 화면 보호기</h3>
      사는 곳의 실제 하늘을 따라 바뀝니다: 낮, 노을, 안개, 비, 밤. 시작 시간은 설정 › 화면 보호기에서 고를 수 있습니다.
    </td>
    <td valign="top"><img src="docs/pond.jpg" alt="밤의 잉어 연못"></td>
  </tr>
  <tr>
    <td colspan="2" valign="top">
      <h3>🎬 내 사진이나 동영상을 배경으로</h3>
      휴대폰에서 사진이나 짧은 동영상을 고르면 홈 화면 배경이 됩니다. 동영상은 먼저 TV에서 시험 재생해 부드럽게 재생되는 것만 씁니다.
      <b>사용하지 않을 때 숨기기</b>를 켜면 10초 동안 버튼을 누르지 않을 때 Dock과 상단 바 버튼이 사라지고 시계만 남습니다. 다음에 누르면 다시 나타나기만 합니다.
      <br><br>
      <img src="docs/live-background.gif" alt="고양이 동영상 배경: Dock과 버튼이 사라져 시계만 남았다가 다시 나타남" width="640">
    </td>
  </tr>
  <tr>
    <td valign="top">
      <h3>🪟 투명 유리, 작은 Dock</h3>
      유리는 세 가지: <b>기본</b>, <b>반투명 유리</b>(패널 뒤를 흐리게), <b>투명</b>(거의 보이지 않는 패널, 글자와 선택 테두리에 부드러운 그림자가 있어 잘 보임). 동영상 배경에서는 고급 TV와 Android 12 이상의 중급 TV에서 반투명 유리가 영상을 실시간으로 따라갑니다(흐림은 GPU가 처리).
      Dock은 60%에서 100%까지 정할 수 있어 배경이 더 많이 보입니다. 앱 목록에서는 원래 크기로 돌아갑니다.
    </td>
    <td valign="top"><img src="docs/clear-glass.jpg" alt="동영상 배경 위의 투명 유리와 작은 Dock"></td>
  </tr>
  <tr>
    <td valign="top">
      <h3>📱 휴대폰에서 고급 설정</h3>
      상단 바의 <b>QR</b> 버튼에서 OK를 누르고 스캔하면 휴대폰에 설정 페이지가 열립니다(같은 네트워크 안에서만, 데이터는 집 밖으로 나가지 않습니다).
      앱 이름 변경, 아이콘 자르기, 사진이나 짧은 동영상 배경, 반투명·투명 유리와 Dock 빛, Dock 작게 하기와 사용하지 않을 때 숨기기, 모든 설정을 파일로 백업하고 다른 TV에서 복원할 수 있습니다. <b>더보기</b> 탭에는 화면 보호기(TV에서 미리 보기), 업데이트, 휴대폰에서 명령을 입력하고 결과를 볼 수 있는 ADB Shell, GitHub 링크도 있습니다.
      누르는 즉시 TV가 바뀝니다. Glass Pro Launcher는 TV 화면이 얼마나 부드러운지 측정해 무거운 효과는 감당할 수 있는 TV에서만 씁니다.
      어떤 변경 때문에 멈추면 기본 모양의 안전 모드로 한 번 다시 시작합니다.
    </td>
    <td valign="top"><img src="docs/phone-settings.jpg" alt="휴대폰 설정 페이지의 「화면」 탭: 유리 종류, Dock 크기 슬라이더, 사용하지 않을 때 숨기기" width="400"></td>
  </tr>
  <tr>
    <td colspan="2" valign="top">
      <h3>🪶 오픈 소스, 가벼움</h3>
      약 <b>1.5 MB</b>. 추적도 광고도 없고, 소스 코드는 모두 공개되어 있습니다.
    </td>
  </tr>
</table>

**그 밖에:** 🏠 홈 버튼을 누르면 언제나 Glass Pro Launcher로 · ⬆️ GitHub에서 자동 업데이트

## 설치

1. **TV에서:** 설정 › My Fire TV › 정보에서 이름을 7번 클릭합니다. 개발자 옵션에서 **ADB 디버깅**과
   Downloader의 **출처를 알 수 없는 앱 설치**를 켭니다.
2. **APK 설치:** 앱스토어에서 **Downloader**를 설치하고 다음 주소를 엽니다.

   ```
   https://github.com/kennethlo321/glass-pro-launcher/releases/latest/download/GlassProLauncher.apk
   ```

3. **Glass Pro Launcher를 열고** VPN 요청을 수락한 뒤 **항상 허용**을 체크하세요. 끝입니다. 홈 버튼을 누르세요.

새 버전은 TV의 **설정 › 업데이트**에서 설치할 수 있습니다. 직접 빌드하거나 컴퓨터로 권한을 설정하는 방법은 [영어 버전](README.md#get-it)을 참고하세요.

## 추천: BV Pro

<a href="https://github.com/kennethlo321/bv-pro"><img src="https://raw.githubusercontent.com/kennethlo321/bv-pro/master/icon.png" alt="BV Pro" width="120"></a>

[BV Pro](https://github.com/kennethlo321/bv-pro)는 같은 제작자가 만든 Android TV용 bilibili 클라이언트입니다. 같은 글래스 스타일 디자인에 재생이 더 안정적이며, 매일 자동으로 업데이트를 확인합니다.

## 크레딧

Glass Pro Launcher는 다음 오픈 소스 프로젝트를 바탕으로 만들었습니다. 자세한 내용은 [영어 버전](README.md#credits-and-licences)을 참고하세요.
[Glass TV](https://github.com/R4maa/glass-tv-launcher)(R4maa),
[Fire TV Glass](https://github.com/ivantrj/firetv-glass-launcher)(ivantrj),
[nagomi](https://github.com/msk1039/nagomi)(잉어 연못, 비상업적 용도만),
[Stickman](https://github.com/MohamedNofal/stickman)(컴퓨터 없는 adb).

Kenneth와 Anthropic의 <b><a href="https://claude.com/claude-code">Claude Code</a></b>가 함께 만들었습니다.

<div align="center">
<br>
<sub>Apple, Amazon, Google과 관련이 없습니다. Apple TV, Fire TV, Google TV, Android TV는 각 소유자의 상표입니다.</sub>
</div>
