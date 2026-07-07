# Cloudflare Tunnel Client Mod PLAN

## 1. Summary

Minecraft クライアントから Cloudflare Tunnel + Cloudflare Access 配下の Dedicated Server へ、通常のマルチプレイ操作に近い形で接続できるクライアント専用 Mod を作る。

MVP は `cloudflared` の自動取得・検証・起動、サーバー追加/編集画面の接続方式追加、Cloudflare Access 認証誘導、接続中プロセス管理、GUI エラー表示、loader/version 別ビルドを含む。

対象 Minecraft バージョンは `1.20.1`、`1.21.1`、`26.1` とする。`26.1` は Fabric/NeoForge を必須対象にし、Forge は公式対応確認後に追加する。

## 2. Scope

### 対象

- クライアント専用 Mod
- Dedicated Server への接続
- Cloudflare Tunnel + Cloudflare Access
- Fabric / Forge / NeoForge
- Windows x64
- Windows ARM64
- Linux x64
- Linux ARM64
- macOS Intel
- macOS Apple Silicon

### 対象外

- サーバー側 Mod
- LAN 公開機能
- Mod による Cloudflare Access 認証情報の保存
- CI での実 Cloudflare Access 環境への必須接続テスト
- MVP での `cloudflared` 自動更新
- MVP での `host:port` 形式の Cloudflare Tunnel 接続

## 3. Project Structure

Stonecutter 中心の Gradle multi-project 構成にする。

```text
cloudflare-tunnel-mod/
├── common/
├── versions/
│   ├── v1_20_1/
│   ├── v1_21_1/
│   └── v26_1/
├── fabric/
├── forge/
└── neoforge/
```

Mod ID は `ctcm`、Java package は `dev.isksss.ctcm` とする。

`common` は Minecraft/loader 非依存にする。責務は以下。

- OS/CPU 判定
- `cloudflared` manifest 選択
- Downloader
- SHA-256 検証
- Process 管理
- Port 管理
- Config path 管理
- Logging
- 例外分類

Minecraft 画面、`ServerData` / `server.dat`、Mixin 差分は `versions` 側で吸収する。loader entrypoint と metadata は各 loader module に閉じる。

依存方向は以下に固定する。

```text
common
   ^
versions
   ^
loader
```

## 4. User-Facing Behavior

サーバー追加/編集画面に接続方式を追加する。

```text
接続方式

(*) Direct
( ) Cloudflare Tunnel
```

接続方式は `Direct` と `Cloudflare Tunnel` の 2 種類とする。

`connectionType` は `server.dat` の既存サーバーエントリへ追加保存する。既存エントリや `connectionType` 未指定のエントリは `Direct` として扱い、既存ユーザーの挙動を変えない。

保存イメージ:

```json
{
  "name": "My Server",
  "address": "play.example.com",
  "connectionType": "cloudflare"
}
```

Cloudflare Tunnel のサーバーアドレスは `play.example.com` のような host のみ許可する。MVP では `host:port` 形式をエラーにする。

UI 文言は `en_us` と `ja_jp` を用意する。

## 5. Connection Flow

### Direct

Direct は Minecraft 標準の接続処理を維持する。

```text
Minecraft
    |
play.example.com
```

### Cloudflare Tunnel

Cloudflare Tunnel は接続開始ごとに空き localhost port を確保し、保存しない。

```text
Minecraft
    |
localhost:<allocatedPort>
    |
cloudflared access tcp
    |
Cloudflare
    |
play.example.com
```

接続開始時の流れ:

1. サーバーエントリの `connectionType` を読む。
2. Cloudflare Tunnel の場合、host 形式を検証する。
3. 空き localhost port を確保する。
4. `cloudflared access tcp --hostname <host> --url localhost:<allocatedPort>` を起動する。
5. tunnel ready を待つ。
6. Minecraft の接続先を `localhost:<allocatedPort>` に差し替える。

認証不足で `cloudflared access tcp` が失敗した場合のみ、`cloudflared access login <host>` を起動してブラウザ認証へ誘導する。認証成功後、`access tcp` を自動再試行する。

Access 認証情報は `cloudflared` の管理領域を利用し、Mod は保持しない。

切断時、選択 Ping 終了時、Minecraft 終了時は該当 `cloudflared` プロセスを終了する。接続中に `cloudflared` が異常終了した場合は自動再起動せず、分かりやすいエラーを表示する。

## 6. Server List Ping

Cloudflare Tunnel エントリの Ping/MOTD/人数取得は、サーバー一覧で該当エントリを選択した時だけ行う。

選択時:

1. 一時 tunnel 用の空き port を確保する。
2. `cloudflared access tcp` を起動する。
3. Minecraft の ping 先を `localhost:<allocatedPort>` に差し替える。
4. Ping 完了、選択解除、または timeout で一時 tunnel を終了する。

全 Cloudflare エントリに対して一覧表示時に tunnel を起動しない。複数プロセス起動、不要な Access 認証、外部通信増加を避けるため。

## 7. cloudflared Management

`cloudflared` は Mod 管理版を優先し、PATH 上の既存 `cloudflared` は MVP では使わない。

固定バージョン manifest 方式にする。PLAN 作成時点の候補は GitHub release `cloudflare/cloudflared@2026.6.1`。

manifest には以下を持たせる。

- `cloudflared` version
- platform key
- download URL
- SHA-256 digest
- archive type
- executable path

配置先:

```text
.minecraft/config/ctcm/bin/<cloudflaredVersion>/<platform>/
```

Linux/macOS は SHA-256 検証後に実行権限を付与する。

Windows ARM64 は公式 arm64 exe が見当たらないため、Windows x64 emulation 前提で `cloudflared-windows-amd64.exe` を使う。公式 arm64 exe が提供された場合は manifest 追加で切り替える。

ダウンロード失敗時は自動連続リトライしない。GUI に理由と `[再試行]` を表示し、ユーザー操作で再試行する。

## 8. Security And Logging

`cloudflared` は公式 GitHub release から取得し、manifest の SHA-256 と照合する。SHA-256 不一致時は実行せず、破棄してエラー表示する。

Mod は以下を保存しない。

- Cloudflare Access token
- Cookie
- 認証 URL
- 認証済み証跡
- Service Token

ログは `ctcm` 専用ログに分ける。GUI の `[ログを見る]` は Mod 専用ログのみ表示し、認証情報らしき値はマスクする。

通常 GUI には Java 例外や stack trace を直接出さない。

エラー分類:

- 未対応 OS/CPU
- ダウンロード失敗
- SHA-256 不一致
- 実行権限設定失敗
- Access 認証失敗
- `cloudflared` 起動失敗
- tunnel ready timeout
- 接続中の異常終了

各エラーには `[再試行]`、`[ログを見る]`、必要に応じて `[閉じる]` を出す。

`cloudflared access tcp` は Cloudflare docs 上、TCP over WebSocket であり、長時間接続には Client-to-Tunnel 推奨という制約がある。MVP では既知制約として採用し、切断時の案内と診断ログで扱う。

## 9. Build, CI, Release

Java target は Minecraft 版ごとに合わせる。

- `1.20.1`: Java 17
- `1.21.1`: Java 17
- `26.1`: Java 25 以上

CI は GitHub Actions の Ubuntu を中心にする。

CI 順序:

```text
Checkout
    |
Build common
    |
JUnit
    |
Build Fabric
    |
Build Forge
    |
Build NeoForge
```

OS 別処理は実 OS matrix ではなく、`common` unit test の疑似 platform で検証する。

実 Cloudflare Access 環境への接続は CI 必須にせず、手動受け入れテストにする。秘密情報と外部サービス依存を CI に持ち込まないため。

配布先は Modrinth 中心とする。CurseForge は後続対応。

## 10. Test Plan

### Unit Test

`common` は JUnit 5 でテストする。Minecraft runtime は不要にする。

対象:

- OS/CPU 判定
- Windows ARM64 の amd64 fallback
- manifest platform selection
- SHA-256 一致/不一致
- ダウンロード成功/失敗
- 権限付与対象判定
- 空き port 確保
- process command 生成
- process ready 検知
- timeout/異常終了分類
- config path 生成
- log masking
- 例外分類

対象外:

- GUI
- Mixin
- Minecraft 画面
- Fabric runtime
- Forge runtime
- NeoForge runtime
- `cloudflared` 実プロセス
- Cloudflare Access 実認証

### Minecraft 依存の検証

- サーバー追加/編集画面に接続方式が出る。
- `server.dat` に `connectionType` が保存される。
- `server.dat` から `connectionType` が復元される。
- 未指定エントリが Direct として読める。
- Direct 接続が既存挙動を壊さない。
- Cloudflare 接続時に localhost へ接続先が差し替わる。
- 選択時 Ping の一時 tunnel が選択解除または timeout で終了する。

### 手動受け入れテスト

- 初回 `cloudflared` ダウンロード
- SHA-256 検証
- Access login のブラウザ起動
- 認証後の自動再試行
- Dedicated Server 接続
- 切断時の process 終了
- 接続中 `cloudflared` 異常終了時のエラー表示
- エラー画面の `[再試行]`
- エラー画面の `[ログを見る]`
- ログ内の秘密情報マスク

## 11. References

- Cloudflare arbitrary TCP:
  - https://developers.cloudflare.com/cloudflare-one/access-controls/applications/non-http/cloudflared-authentication/arbitrary-tcp/
- Cloudflare Tunnel protocol notes:
  - https://developers.cloudflare.com/cloudflare-one/networks/connectors/cloudflare-tunnel/routing-to-tunnel/protocols/
- cloudflared release candidate:
  - https://github.com/cloudflare/cloudflared/releases/tag/2026.6.1
- Fabric 26.1:
  - https://fabricmc.net/2026/03/14/261.html
- NeoForge 26.1:
  - https://neoforged.net/news/26.1release/

## 12. Open Risks

- `cloudflared access tcp` は長時間 TCP 接続向けに推奨されていないため、Minecraft 接続の安定性は実環境で確認する必要がある。
- `26.1` の Forge 対応は未確定のため、MVP では Fabric/NeoForge を必須対象にし、Forge は公式対応確認後に追加する。
- Windows ARM64 は専用 `cloudflared` binary が見当たらないため、x64 emulation 前提になる。
- GUI/Mixin は Minecraft 版差分の影響が大きいため、`versions` ごとの手動確認が必要になる。
