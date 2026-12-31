
import os, glob
from PIL import Image, ImageDraw, ImageFont
root="/home/mahdiwafy/apps/keyvault"
logo=Image.open("/home/mahdiwafy/.hermes/cache/documents/native-inputs/00a0b914b3c8a7e8ce0d4bae7d1a04f12606d517ed0af5344d6ec401ab607e1e/img_0a46e9b09db3.png").convert("RGBA")
def rounded(img,w,r=0.22):
    im=img.resize((w,w),Image.LANCZOS); mask=Image.new("L",(w,w),0)
    ImageDraw.Draw(mask).rounded_rectangle((0,0,w-1,w-1),radius=int(w*r),fill=255)
    out=Image.new("RGBA",(w,w),(0,0,0,0)); out.paste(im,(0,0),mask); return out
def icon_png(path,w):
    rounded(logo,w).save(path)
def banner(path,W,H,text=None):
    bg=Image.new("RGB",(W,H),(0,66,229)); px=bg.load()
    for y in range(H):
        for x in range(W):
            t=x/W*0.5+y/H*0.5; px[x,y]=(int(10*(1-t)),int(66-30*t),int(229-60*t))
    s=min(W,H)
    tile=rounded(logo,int(s*0.62) if W<600 or H<400 else 240)
    if text:
        bg.paste(tile,(int(W*0.06),int((H-tile.size[1])/2)),tile)
        d=ImageDraw.Draw(bg)
        fs=max(14,int(min(W,H)*0.10))
        try: f=ImageFont.truetype("/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf",fs); f2=ImageFont.truetype("/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf",max(11,int(fs*0.38)))
        except Exception: f=f2=ImageFont.load_default()
        d.text((int(W*0.06)+tile.size[0]+int(W*0.04), int(H*0.30)),"KeyVault",fill="white",font=f)
        d.text((int(W*0.06)+tile.size[0]+int(W*0.04), int(H*0.30)+int(fs*1.15)),text,fill=(205,222,255),font=f2)
    else:
        bg.paste(tile,((W-tile.size[0])//2,(H-tile.size[1])//2),tile)
    bg.save(path)
for p,w in [("common/src/androidMain/res/mipmap-mdpi/ic_launcher.png",48),("common/src/androidMain/res/mipmap-hdpi/ic_launcher.png",72),("common/src/androidMain/res/mipmap-xhdpi/ic_launcher.png",96),("common/src/androidMain/res/mipmap-xxhdpi/ic_launcher.png",144),("common/src/androidMain/res/mipmap-xxxhdpi/ic_launcher.png",192),("common/src/commonMain/composeResources/drawable-xhdpi/ic_keyvault.png",512),("common/src/commonMain/composeResources/drawable-xxxhdpi/ic_logo_keyvault.png",144),("common/src/commonMain/composeResources/drawable-xhdpi/ic_logo_keyvault.png",512),("desktopApp/icon.png",512),("desktopApp/src/jvmMain/resources/icon.png",512),("desktopApp/src/jvmMain/resources/tray-windows.png",440),("artwork/ic_launcher_web.png",512),("server/web/src/assets/logo.png",256),("server/web/public/apple-touch-icon.png",180),("server/web/public/favicon-16x16.png",16),("server/web/public/favicon-32x32.png",32),("browserExtension/public/icon/128.png",128),("browserExtension/public/icon/48.png",48),("browserExtension/public/icon/32.png",32),("browserExtension/public/icon/16.png",16)]:
    icon_png(f"{root}/{p}",w)
# ico + icns
ic=rounded(logo,256); ic.save(f"{root}/desktopApp/icon.ico",sizes=[(16,16),(24,24),(32,32),(48,48),(64,64),(128,128),(256,256)])
ic.save(f"{root}/server/web/public/favicon.ico",sizes=[(16,16),(32,32),(64,64)])
icns=rounded(logo,1024)
try: icns.save(f"{root}/desktopApp/icon.icns",format="ICNS",sizes=[(16,16),(32,32),(64,64),(128,128),(256,256),(512,512),(1024,1024)])
except Exception as e: print("icns fail", e)
# msix assets
for p in glob.glob(f"{root}/desktopApp/msix/Assets/*.png"):
    n=os.path.basename(p)
    w,h=Image.open(p).size
    if "Wide" in n: banner(p,w,h,"Password manager")
    else: icon_png(p,min(w,h))
# ios icons
for p in glob.glob(f"{root}/iosApp/iosApp/Assets.xcassets/AppIcon.appiconset/*.png"):
    w,h=Image.open(p).size; icon_png(p,min(w,h))
# artwork promo
banner(f"{root}/artwork/Promo.png",1024,500,"Open-source password manager")
banner(f"{root}/artwork/promote.png",1024,500,"Open-source password manager")
banner(f"{root}/artwork/thumbnail.png",1280,720,"Android · Windows · Browser")
# website screenshots -> branded placeholder cards
for p in glob.glob(f"{root}/server/web/src/assets/screenshots/*.png"):
    w,h=Image.open(p).size
    label=os.path.basename(p)[:-4].replace("-"," ")
    banner(p,w,h,label)
print("asset pass done")
