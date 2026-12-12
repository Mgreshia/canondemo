# Canon Demo

メロディーを Java のメソッドチェーンで書くと、カノン進行の伴奏と一緒に演奏するサンプルアプリです。

## メロディーを書く

曲を書き換えるときは `MelodyDemo.start()` の本体だけを編集します。初期状態では `start()` は空なので、以下の16小節の例を貼り付けるか、自分のメロディーを書いてください。音を1拍ずつ、1小節に4音並べ、8小節の区切りで `.play()` を呼びます。 [MelodyDemo.java](src/main/java/com/example/music/MelodyDemo.java)

```java
public void start() {
    new Melody()
            .D().FSharp().A().FSharp()
            .E().CSharp().A().E()
            .FSharp().D().B().D()
            .CSharp().A().FSharp().A()
            .B().G().D().B()
            .A().FSharp().D().A()
            .G().B().D().B()
            .A().E().CSharp().A()
            .FSharp().FSharp().D().A()
            .CSharp().A().E().A()
            .B().FSharp().D().FSharp()
            .FSharp().CSharp().A().A()
            .B().G().D().G()
            .D().D().A().A()
            .G().D().B().D()
            .CSharp().E().A().A()
            .play();
}
```

各小節では、対応する3音から好きな順番で4音選べます。VS Code の入力補完にも、その位置で選べる音が表示されます。

| 小節 | 伴奏 | 選べる音 |
| --- | --- | --- |
| 1・6 | D | `D()`、`FSharp()`、`A()` |
| 2・8 | A | `A()`、`CSharp()`、`E()` |
| 3 | Bm | `B()`、`D()`、`FSharp()` |
| 4 | F♯m | `FSharp()`、`A()`、`CSharp()` |
| 5・7 | G | `G()`、`B()`、`D()` |

メロディーの長さは、`.play()` の前に8小節分ずつ音を足したり減らしたりして調整できます。伴奏は **D → A → Bm → F♯m → G → D → G → A** を8小節ごとに繰り返します。演奏の最後に、D メジャーの三和音（D・F♯・A）が4拍鳴ります。

## 音楽経験者向け
[MelodyActionImpl.java](src/main/java/com/example/music/MelodyActionImpl.java)クラスや[melody.ag](src/main/silverchain/melody.ag)ファイルを書き換えることで、指定したい進行や利用可能な音、BPM、ピッチなどを変更することができます。
色々触って遊んでみましょう。

## 実行する

JDK 25 と Apache Maven を使います。メロディーを書いたら、プロジェクトのルートで次を実行します。

```sh
mvn package
java -jar target/canondemo-1.0-SNAPSHOT.jar
```

MIDI の音声出力を利用できない環境では、演奏内容を `target/melody.mid` に保存します。
