from PIL import Image, ImageDraw

# 创建首页图标 - 未选中状态 (灰色)
img = Image.new('RGBA', (48, 48), (0, 0, 0, 0))
draw = ImageDraw.Draw(img)
# 绘制房子形状
draw.polygon([(24, 8), (8, 24), (12, 24), (12, 40), (20, 40), (20, 30), (28, 30), (28, 40), (36, 40), (36, 24), (40, 24)], fill=(153, 153, 153, 255))
img.save('static/images/home.png')

# 创建首页图标 - 选中状态 (橙色)
img2 = Image.new('RGBA', (48, 48), (0, 0, 0, 0))
draw2 = ImageDraw.Draw(img2)
draw2.polygon([(24, 8), (8, 24), (12, 24), (12, 40), (20, 40), (20, 30), (28, 30), (28, 40), (36, 40), (36, 24), (40, 24)], fill=(255, 107, 53, 255))
img2.save('static/images/home-active.png')

print('首页图标创建成功')
