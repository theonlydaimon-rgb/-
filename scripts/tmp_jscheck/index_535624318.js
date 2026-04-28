
;(()=>{

    /^http(s*):\/\//.test(location.href) || alert('璇峰厛閮ㄧ讲鍒?localhost 涓嬪啀璁块棶');
    layui.extend({
        tinymce: '{/}./tinymce/tinymce'
    }).use(['tinymce', 'util', 'layer'], function () {
        var tinymce = layui.tinymce

        var util = layui.util;

        var edit = tinymce.render({
            elem: "#edit"
            , height: 600
            // ...
            // 鍏朵綑閰嶇疆鍙弬鑰冨畼鏂规枃妗?
        },(opt)=>{
            //鍔犺浇瀹屾垚鍚庡洖璋?
        });

        tinymce.render({
            elem: "#edit2"
            , height: 200
        });

        util.event('lay-event', {
            getContent:() => {
                var content = tinymce.get('#edit').getContent()
                layer.alert(content)
            },
            setContent:() => {
                tinymce.get('#edit').setContent('鐐瑰嚮鎸夐挳璁剧疆鐨勫唴瀹癸細<span style="color: #e03e2d;">' + new Date()+'</span>')
            },
            clearContent:() => {
                tinymce.get('#edit').setContent('')
            },
            insertContent:() => {
                tinymce.get('#edit').insertContent('<b>鎻掑叆鍐呭</b>')
            },
            getText:() => {
                var text = tinymce.get('#edit').getContent({format:'text'})
                layer.alert(text)
            },
            reload:() => {
                tinymce.reload({
                    elem:'#edit'
                    // 鎵€鏈夊弬鏁伴兘鍙互閲嶆柊璁剧疆 ...
                },(opt) => {
                    //閲嶈浇瀹屾垚鍚庡洖璋冨嚱鏁帮紝浼氭妸鎵€鏈夊弬鏁板洖浼狅紝
                    //閲嶈浇浠呬粎閲嶆柊娓叉煋缂栬緫鍣紝涓嶄細娓呯┖textarea锛屽彲鎵嬪姩娓呯┖鎴栬缃?
                    tinymce.get('#edit').setContent('')
                })
            },
            destroy:()=>{
                tinymce.get('#edit').destroy()
            },
            render:()=>{
                tinymce.render({elem:'#edit',height:'500px'})
            }
        });


    });

})();

