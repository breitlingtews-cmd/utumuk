import uno
from com.sun.star.beans import PropertyValue
from com.sun.star.container import NoSuchElementException

def prop(name, value):
    p = PropertyValue()
    p.Name = name
    p.Value = value
    return p

ctx = uno.getComponentContext()
smgr = ctx.ServiceManager
provider = smgr.createInstanceWithContext('com.sun.star.configuration.ConfigurationProvider', ctx)

# Common font replacement table used by Tools > Options > LibreOffice > Fonts.
access = provider.createInstanceWithArguments(
    'com.sun.star.configuration.ConfigurationUpdateAccess',
    (prop('nodepath', '/org.openoffice.Office.Common/Font/Substitution'),)
)

pairs = [
    ('宋体', 'SimSun'),
    ('SimSun', 'SimSun'),
    ('新宋体', 'NSimSun'),
    ('NSimSun', 'NSimSun'),
    ('微软雅黑', 'SimSun'),
    ('Microsoft YaHei', 'SimSun'),
    ('MicrosoftYaHei', 'SimSun'),
    ('幼圆', 'SimSun'),
    ('YouYuan', 'SimSun'),
    ('楷体', 'NSimSun'),
    ('楷体_GB2312', 'NSimSun'),
    ('KaiTi', 'NSimSun'),
    ('KaiTi_GB2312', 'NSimSun'),
    ('Kaiti_GB2312', 'NSimSun'),
    ('仿宋', 'SimSun'),
    ('仿宋_GB2312', 'SimSun'),
    ('FangSong', 'SimSun'),
    ('黑体', 'SimHei'),
    ('SimHei', 'SimHei'),
]

access.setPropertyValue('Replacement', True)

try:
    fonts_node = access.getByName('FontPairs')
except NoSuchElementException:
    fonts_node = access.createInstance()
    access.insertByName('FontPairs', fonts_node)

for i, (source, target) in enumerate(pairs, start=1):
    node_name = 'pdf-font-%02d' % i
    try:
        node = fonts_node.getByName(node_name)
    except NoSuchElementException:
        node = fonts_node.createInstance()
        fonts_node.insertByName(node_name, node)
    for key, value in (
        ('ReplaceFont', source),
        ('SubstituteFont', target),
        ('Always', True),
        ('OnScreenOnly', False),
    ):
        node.setPropertyValue(key, value)

access.commitChanges()
print('configured', len(pairs), 'font replacement pairs')
