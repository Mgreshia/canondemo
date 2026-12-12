package com.example.music;

public class MelodyDemo {

    /**
     * このメソッドに、演奏したいメロディを記述します。
     *
     * <p>
     * <strong>記述例</strong>
     * </p>
     * <pre>
     * // カノン進行に合わせて、各小節の音を4つずつつなげる。
     * new Melody()
     *         .D().FSharp().A().FSharp()     // 1小節目: D
     *         .E().CSharp().A().E()          // 2小節目: A
     *         .FSharp().D().B().D()          // 3小節目: Bm
     *         .CSharp().A().FSharp().A()     // 4小節目: F#m
     *         .B().G().D().B()               // 5小節目: G
     *         .A().FSharp().D().A()          // 6小節目: D
     *         .G().B().D().B()               // 7小節目: G
     *         .A().E().CSharp().A()          // 8小節目: A
     *         .FSharp().FSharp().D().A()     // 以下、8小節ごとに好きな回数繰り返し
     *         .CSharp().A().E().A()
     *         .B().FSharp().D().FSharp()
     *         .FSharp().CSharp().A().A()
     *         .B().G().D().G()
     *         .D().D().A().A()
     *         .G().D().B().D()
     *         .CSharp().E().A().A()
     *         .play();
     * </pre>
     */
    public void start() {
        // カノン進行に合わせて、各小節の音を4つずつつなげる。
    }

}
