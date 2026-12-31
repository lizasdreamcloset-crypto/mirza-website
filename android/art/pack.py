from PIL import Image;import glob,os
D='/home/user/mirza-website/android/app/src/main/res/drawable-nodpi/';os.makedirs(D,exist_ok=True)
f=sorted(glob.glob('out/*.png'));o=Image.new('RGB',(4*300,3*300),'#eef3ee');t=0
for i,x in enumerate(f):
  im=Image.open(x);im=im.crop(im.getbbox());w,h=im.size;n=max(w,h);q=Image.new('RGBA',(n+8,n+8));q.paste(im,((n+8-w)//2,(n+8-h)//2));q=q.resize((264,264),1)
  p=D+'d3_'+os.path.basename(x)[:-4]+'.webp';q.save(p,quality=88,method=6);t+=os.path.getsize(p)
  if i//4==2:o.paste('#0d1f19',(i%4*300,600,i%4*300+300,900))
  o.paste(q,(i%4*300+18,i//4*300+18),q)
o.save('sheet.png');print(t)
