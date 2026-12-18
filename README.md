# ポイントまとめ帳

楽天ポイント、PayPayポイントなど、いくつものポイントサービスの残高と有効期限をひとつの画面でまとめて管理する Web アプリです。

**[プロジェクト紹介ページを見る](https://juuuuhs.github.io/point-manager/)**

![ダッシュボード](docs/images/dashboard.png)

## 作った理由

日本で生活する中で、ポイントサービスに登録したまま忘れてしまい、気づかないうちに期限が切れる不便さを感じました。
「どのサービスに、いくら、いつまで残っているか」を一か所で確認できれば失効を防げると考え、このアプリを作りました。

## 主な機能

### 一般ユーザー
| 機能 | 内容 |
|---|---|
| 会員登録・ログイン | メールアドレスでログイン。パスワードは BCrypt でハッシュ化して保存 |
| ポイントアカウント管理 | 利用しているポイントサービスを登録・編集・削除。登録後は残高画面へ自動で移動 |
| 残高管理 | 有効期限ごとに残高を登録（通常ポイント / 期間限定ポイント） |
| ポイント使用 | 残高からポイントを使用し、利用履歴を記録。残高不足の場合はエラー表示 |
| ダッシュボード | 合計ポイント、30日以内に失効するポイント、しばらく使っていないアカウント、開催中のキャンペーンを表示 |

### 管理者
| 機能 | 内容 |
|---|---|
| ポイントサービス管理 | 選択できるポイントサービス（名前・公式URL）の登録・編集・削除 |
| キャンペーン管理 | 各サービスで開催中のキャンペーン（期間・URL）の登録・編集・削除 |

## 画面

| トップページ | マイポイント（アカウント一覧） |
|---|---|
| ![トップページ](docs/images/home.png) | ![マイポイント](docs/images/accounts.png) |

| 残高・ポイント使用・利用履歴 | 会員登録 |
|---|---|
| ![残高](docs/images/balances.png) | ![会員登録](docs/images/signup.png) |

## 設計で工夫した点

- **他サービスのパスワードは保存しない**
  ポイントサービスのログイン情報を預かると、漏えいしたときの被害が大きくなります。そのため、このアプリでは「公式サイトへのリンク」だけを持ち、ログインは各公式サイトで行う設計にしました。
- **ポイント使用はトランザクションで処理**
  「残高を減らす」「残高が 0 になったら行を削除」「利用履歴を追加」「最終利用日を更新」を `@Transactional` でひとつにまとめ、途中で失敗したらすべて取り消されるようにしました。
- **残高不足を SQL で防止**
  `UPDATE ... SET points = points - #{amount} WHERE id = #{id} AND points >= #{amount}` のように条件を付け、更新件数が 0 件なら残高不足として扱います。
- **他人のデータを操作できないようにする**
  アカウントや残高を検索するときは、必ずログイン中のユーザー ID も条件に入れています。URL の番号を書き換えても他人のデータは見えません。
- **ユーザー画面と管理者画面の分離**
  Spring Security で `/admin/**` を `ROLE_ADMIN` のみに制限しています。

## 使用技術

| 分類 | 技術 |
|---|---|
| 言語 | Java 21 |
| フレームワーク | Spring Boot 3.5.7, Spring Security |
| DB アクセス | MyBatis 3.0.5 |
| データベース | MySQL 8 |
| 画面 | Thymeleaf, Bootstrap 5.3, Bootstrap Icons |
| ビルド | Maven |
| 開発環境 | IntelliJ IDEA |

## 構成

```
Controller（画面とのやり取り）
   ↓
Service（業務ルール・トランザクション）
   ↓
Mapper（MyBatis の SQL）
   ↓
MySQL
```

```
src/main/java/com/pointmanager
├── config       … Spring Security の設定
├── controller   … 画面ごとのコントローラー
├── service      … 業務ロジック
├── mapper       … MyBatis の Mapper インターフェース
└── dto          … データの入れ物
src/main/resources
├── mapper       … SQL を書いた XML
├── templates    … Thymeleaf の画面
├── static/css   … デザイン
└── db/schema.sql … テーブル作成 SQL
```

## テーブル

| テーブル | 内容 |
|---|---|
| users | 会員（メール、ハッシュ化したパスワード、ニックネーム、権限） |
| point_services | ポイントサービスの種類（管理者が登録） |
| point_accounts | ユーザーが利用しているポイントサービス |
| point_balances | 有効期限ごとの残高 |
| point_usages | ポイントの利用履歴 |
| point_campaigns | 各サービスのキャンペーン |

## ローカルでの起動方法

1. MySQL に `pointdb` データベースを作成し、`src/main/resources/db/schema.sql` を実行します。
2. `src/main/resources/application-secret.yml.example` をコピーして `application-secret.yml` を作り、MySQL のユーザー名とパスワードを入力します。
3. IntelliJ で `PointManagerApplication` を実行します。
4. ブラウザで `http://localhost:8082` を開きます。

管理者アカウントにしたい場合は、会員登録後に次の SQL を実行してください。

```sql
UPDATE users SET role = 'ROLE_ADMIN' WHERE email = '登録したメールアドレス';
```
