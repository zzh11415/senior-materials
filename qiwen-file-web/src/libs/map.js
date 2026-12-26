import _asset0 from '_a/images/file/file_unknown.png'
import _asset1 from '_a/images/file/file_avi.png'
import _asset2 from '_a/images/file/file_powershell.png'
import _asset3 from '_a/images/file/file_c.png'
import _asset4 from '_a/images/file/file_c++.png'
import _asset5 from '_a/images/file/file_csharp.png'
import _asset6 from '_a/images/file/file_css.png'
import _asset7 from '_a/images/file/file_go.png'
import _asset8 from '_a/images/file/file_python.png'
import _asset9 from '_a/images/file/file_stylus.png'
import _asset10 from '_a/images/file/file_less.png'
import _asset11 from '_a/images/file/file_nginx.png'
import _asset12 from '_a/images/file/file_objective_c.png'
import _asset13 from '_a/images/file/file_scss.png'
import _asset14 from '_a/images/file/file_sass.png'
import _asset15 from '_a/images/file/file_csv.png'
import _asset16 from '_a/images/file/file_dmg.png'
import _asset17 from '_a/images/file/dir.png'
import _asset18 from '_a/images/file/file_word.svg'
import _asset19 from '_a/images/file/file_exe.png'
import _asset20 from '_a/images/file/file_html.png'
import _asset21 from '_a/images/file/file_jar.png'
import _asset22 from '_a/images/file/file_java.png'
import _asset23 from '_a/images/file/file_js.png'
import _asset24 from '_a/images/file/file_json.png'
import _asset25 from '_a/images/file/file_jsp.png'
import _asset26 from '_a/images/file/file_kotlin.png'
import _asset27 from '_a/images/file/file_music.png'
import _asset28 from '_a/images/file/file_flac.svg'
import _asset29 from '_a/images/file/file_oa.png'
import _asset30 from '_a/images/file/file_open.png'
import _asset31 from '_a/images/file/file_pdf.png'
import _asset32 from '_a/images/file/file_php.png'
import _asset33 from '_a/images/file/file_ppt.svg'
import _asset34 from '_a/images/file/file_properties.png'
import _asset35 from '_a/images/file/file_r.png'
import _asset36 from '_a/images/file/file_rar.png'
import _asset37 from '_a/images/file/file_rust.png'
import _asset38 from '_a/images/file/file_rtf.png'
import _asset39 from '_a/images/file/file_shell.png'
import _asset40 from '_a/images/file/file_sql.png'
import _asset41 from '_a/images/file/file_svg.png'
import _asset42 from '_a/images/file/file_swift.png'
import _asset43 from '_a/images/file/file_typescript.png'
import _asset44 from '_a/images/file/file_txt.png'
import _asset45 from '_a/images/file/file_vue.png'
import _asset46 from '_a/images/file/file_excel.svg'
import _asset47 from '_a/images/file/file_xml.png'
import _asset48 from '_a/images/file/file_zip.png'
import _asset49 from '_a/images/file/file_7z.svg'
import _asset50 from '_a/images/file/file_tar.svg'
import _asset51 from '_a/images/file/file_markdown.png'
import _asset52 from '_a/images/file/file_yaml.png'
/**
 * 存放一些静态变量、Map 等全局可用的变量
 * @author 小鲤鱼听听
 */
/**
 * 未知文件类型图标
 */
export const unknownImg = _asset0

/**
 * 文件类型图标 Map 映射
 */
export const fileImgMap = new Map([
	['avi', _asset1],
	['bat', _asset2],
	['c', _asset3],
	['c++', _asset4],
	['c#', _asset5],
	['css', _asset6],
	['go', _asset7],
	['py', _asset8],
	['styl', _asset9],
	['less', _asset10],
	['conf', _asset11],
	['m', _asset12],
	['scss', _asset13],
	['sass', _asset14],
	['csv', _asset15],
	['dmg', _asset16],
	['dir', _asset17],
	['doc', _asset18],
	['docx', _asset18],
	['exe', _asset19],
	['html', _asset20],
	['jar', _asset21],
	['java', _asset22],
	['js', _asset23],
	['json', _asset24],
	['jsp', _asset25],
	['kt', _asset26],
	['mp3', _asset27],
	['flac', _asset28],
	['oa', _asset29],
	['open', _asset30],
	['pdf', _asset31],
	['php', _asset32],
	['ppt', _asset33],
	['pptx', _asset33],
	['properties', _asset34],
	['r', _asset35],
	['rar', _asset36],
	['rs', _asset37],
	['rtf', _asset38],
	['sh', _asset39],
	['sql', _asset40],
	['svg', _asset41],
	['swift', _asset42],
	['ts', _asset43],
	['txt', _asset44],
	['vue', _asset45],
	['xls', _asset46],
	['xlsx', _asset46],
	['xml', _asset47],
	['zip', _asset48],
	['7z', _asset49],
	['tar', _asset50],
	['md', _asset51],
	['markdown', _asset51],
	['yaml', _asset52],
	['yml', _asset52]
])

/**
 * 支持使用 onlyoffice 打开的文件格式
 */
export const officeFileType = ['ppt', 'pptx', 'doc', 'docx', 'xls', 'xlsx']

/**
 * markdown 文件后缀
 */
export const markdownFileType = ['markdown', 'md']

/**
 * 文件展示模式选择列表时，所有可供选择的表格列名
 */
export const allColumnList = [
	'extendName',
	'fileSize',
	'uploadTime',
	'deleteTime'
]

/**
 * 可以用代码编辑器打开的文件后缀和 解析语言、 codemirror 解析模式 mode 映射关系
 * language：解析语言,
 * mime: codemirror 解析模式
 */
export const fileSuffixCodeModeMap = new Map([
	['c', { language: 'C', mime: 'text/x-csrc' }],
	['c++', { language: 'C++', mime: 'text/x-c++src' }],
	['c#', { language: 'C#', mime: 'text/x-csharp' }],
	['m', { language: 'Objective-C', mime: 'text/x-objectivec' }],
	['go', { language: 'GO', mime: 'text/x-go' }],
	['kt', { language: 'Kotlin', mime: 'text/x-kotlin' }],
	['css', { language: 'CSS', mime: 'text/css' }],
	['less', { language: 'Less', mime: 'text/x-less' }],
	['php', { language: 'PHP', mime: 'text/x-php' }],
	['bat', { language: 'PowerShell', mime: 'application/x-powershell' }],
	['py', { language: 'Python', mime: 'text/x-python' }],
	['properties', { language: 'Properties', mime: 'text/x-properties' }],
	['R', { language: 'R', mime: 'text/x-rsrc' }],
	['rs', { language: 'Rust', mime: 'text/x-rustsrc' }],
	['scss', { language: 'Scss', mime: 'text/x-scss' }],
	['sass', { language: 'Sass', mime: 'text/x-sass' }],
	['sh', { language: 'Shell', mime: 'text/x-sh' }],
	['styl', { language: 'stylus', mime: 'text/x-styl' }],
	['xml', { language: 'XML', mime: 'text/xml' }],
	['html', { language: 'HTML', mime: 'text/html' }],
	['http', { language: 'HTTP', mime: 'text/http' }],
	['conf', { language: 'Nginx', mime: 'text/x-nginx-conf' }],
	['java', { language: 'Java', mime: 'text/x-java' }],
	['js', { language: 'JavaScript', mime: 'text/javascript' }],
	['ts', { language: 'Typescript', mime: 'text/typescript' }],
	['json', { language: 'JSON', mime: 'application/json' }],
	['jsp', { language: 'JSP', mime: 'application/x-jsp' }],
	['txt', { language: '', mime: '' }],
	['vue', { language: 'HTML', mime: 'text/html' }],
	['sql', { language: 'SQL', mime: 'text/x-sql' }],
	['swift', { language: 'Swift', mime: 'text/x-swift' }],
	['yml', { language: 'YAML', mime: 'text/x-yaml' }]
])

/**
 * codemirror 编辑器代码高亮主题列表
 */
export const codeMirrorThemeList = [
	'3024-day',
	'3024-night',
	'abbott',
	'abcdef',
	'ambiance-mobile',
	'ambiance',
	'ayu-dark',
	'ayu-mirage',
	'base16-dark',
	'base16-light',
	'bespin',
	'blackboard',
	'cobalt',
	'colorforth',
	'darcula',
	'dracula',
	'duotone-dark',
	'duotone-light',
	'eclipse',
	'elegant',
	'erlang-dark',
	'gruvbox-dark',
	'hopscotch',
	'icecoder',
	'idea',
	'isotope',
	'juejin',
	'lesser-dark',
	'liquibyte',
	'lucario',
	'material-darker',
	'material-ocean',
	'material-palenight',
	'material',
	'mbo',
	'mdn-like',
	'midnight',
	'monokai',
	'moxer',
	'neat',
	'neo',
	'night',
	'nord',
	'oceanic-next',
	'panda-syntax',
	'paraiso-dark',
	'paraiso-light',
	'pastel-on-dark',
	'railscasts',
	'rubyblue',
	'seti',
	'shadowfox',
	'solarized',
	'ssms',
	'the-matrix',
	'tomorrow-night',
	'tomorrow-night-bright',
	'tomorrow-night-eighties',
	'ttcn',
	'twilight',
	'vibrant-ink',
	'xq-dark',
	'xq-light',
	'yeti',
	'yonce',
	'zenburn'
]

/**
 * codemirror 编辑器代码字体大小
 */
export const fontSizeList = [12, 14, 16, 18, 20, 22, 24, 26, 28, 30]
