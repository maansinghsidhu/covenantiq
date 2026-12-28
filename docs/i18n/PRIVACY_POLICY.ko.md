# 개인정보 처리방침 — CovenantIQ

**시행일:** 2026년 12월 28일  
**개발사:** Northfield Software LTD (Maani Singh)  
**주소:** 89 Queens Head Road, Birmingham, UK  
**문의:** support@northfieldsoftware.co.uk  

## 1. 오프라인 우선 아키텍처
CovenantIQ는 Room SQLite 및 DataStore Preferences를 사용하여 HOA CC&amp;R 문서, 규약 북마크, 소유자 메모, 위반 시정 타임라인, 준수 체크리스트를 기기 내에 로컬로 저장합니다. 핵심 기능은 계정이나 인터넷 연결을 필요로 하지 않습니다.

## 2. 선택적 클라우드 동기화 (CovenantIQ Pro)
설정에서 Google Credential Manager로 로그인을 선택하면, CovenantIQ는 격리된 Firebase Identity Platform 테넌트 (covenantiq-n4y1j) 및 Cloud Firestore 데이터베이스 (covenantiq)를 사용하여 사용자 ID (/users/{uid}/...) 하에 모든 기기 간 속성 바인더를 동기화합니다. 언제든지 로그아웃할 수 있습니다.

## 3. 선택적 AI 벌금 통지서 심사관 (CovenantIQ Pro)
온라인 상태에서 **통지서 교차 검증**을 탭하면, 제출한 위반 통지서 텍스트/이미지와 관련 CC&amp;R 발췌문만 Firebase AI Logic (gemini-2.5-flash)으로 전송되어 컴플라이언스 요약 및 이사회 답변서 초안을 생성합니다. 오프라인 시에는 네트워크 호출 없이 로컬 규칙 매칭이 실행됩니다.

## 4. 결제 및 데이터 보유
인앱 구독은 Google Play Billing을 통해 안전하게 처리됩니다. CovenantIQ에는 타사 광고 네트워크나 행동 추적기가 포함되어 있지 않습니다. 클라우드에 동기화된 데이터의 삭제를 요청하려면 support@northfieldsoftware.co.uk으로 문의하세요.
