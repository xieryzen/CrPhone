from PIL import Image, ImageDraw, ImageFont
from pathlib import Path
import random
OUT=Path(__file__).parent
W,H=640,360
F='/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf'
B='/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf'
def t(d,xy,s,z=14,c='#eaf0ff',b=False,a=None):
    d.text(xy,s,font=ImageFont.truetype(B if b else F,z),fill=c,anchor=a)
def r(d,box,c,rad=5): d.rounded_rectangle(box,rad,fill=c)
def wrap(s,n=32):
    out=[]; line=''
    for word in s.split():
        if len(line+' '+word)>n and line: out.append(line);line=word
        else: line=(line+' '+word).strip()
    return out+[line]
def landscape(im,box,front=False):
    x,y,w,h=box; d=ImageDraw.Draw(im)
    d.rectangle((x,y,x+w,y+h),fill='#82b8ce')
    d.rectangle((x,y+int(h*.52),x+w,y+h),fill='#527c57')
    d.polygon([(x+w*.43,y+h*.52),(x+w*.55,y+h*.52),(x+w*.87,y+h),(x+w*.09,y+h)],fill='#b4a08c')
    for p in [.12,.82]:
        xx=x+w*p; yy=y+h*.57
        d.rectangle((xx-6,yy-h*.25,xx+6,yy+h*.16),fill='#765643')
        d.rectangle((xx-20,yy-h*.35,xx+20,yy-h*.16),fill='#3f7258')
        d.rectangle((xx-15,yy-h*.43,xx+15,yy-h*.25),fill='#589064')
    if front:
        xx=x+w*.5; yy=y+h*.47
        d.rectangle((xx-24,yy-23,xx+24,yy+25),fill='#dab194')
        d.rectangle((xx-24,yy-25,xx+24,yy-12),fill='#593f38')
        for ex in [-12,12]: d.rectangle((xx+ex-4,yy-4,xx+ex+4,yy+3),fill='#272a36')
        d.rectangle((xx-30,yy+25,xx+30,yy+79),fill='#5c64a8')
        d.rectangle((xx-8,yy+10,xx+8,yy+13),fill='#a76f6e')
apps=['Pesan','Panggil','Kamera','Galeri','Feed','Tema','Kontak','Grup','Peta']
def home(n):return ('home','CrPhone',apps,n,'Scroll • pilih')
def menu(title,rows,sel=0,foot='Klik kiri • pilih'):return ('menu',title,rows,sel,foot)
def view(title,front=False,foot='R • balik  |  Klik • foto'):return ('view',title,front,0,foot)
def panel(title,rows,sel=0,foot=''):
    names={'Panel teks':'Kirim','Panel posting':'Kirim','Panel kirim foto':'Kirim','Panel komentar':'Komentar','Buat grup':'Buat grup','Undang anggota':'Undang anggota','Panel pesan grup':'Kirim'}
    return ('menu',names[title],rows,sel,foot) if title in names else ('desktop',title,rows,sel,foot)
def blank(banner=''):return ('blank',banner,[],0,'')
def draw_screen(im,s,phase):
    d=ImageDraw.Draw(im);kind,title,rows,sel,foot=s
    if kind=='desktop':
        r(d,(330,36,619,319),'#111a30',10); r(d,(340,46,609,75),'#26344e')
        t(d,(351,61),title,14,b=True,a='lm')
        for i,ss in enumerate(rows):
            yy=89+i*33;r(d,(341,yy,608,yy+28),'#aa4168' if i==sel else '#24324b',5)
            t(d,(351,yy+14),ss,12,b=i==sel,a='lm')
        t(d,(474,307),foot,10,'#bdc5da',a='mm');return
    landscape(im,(330,36,289,283))
    if kind=='blank':
        if title:
            r(d,(354,49,594,91),'#121b30'); t(d,(474,60),title,13,b=True,a='ma');t(d,(474,78),'CrPhone • Z untuk buka',11,a='ma')
        else:
            t(d,(474,174),'+',18,'white',a='mm')
        return
    x,y,w,h=400,44,183,267
    r(d,(x-5,y-5,x+w+5,y+h+5),'#080e1c',14)
    r(d,(x,y,x+w,y+h),'#172239',10)
    if kind=='view':
        landscape(im,(x,y,w,h),rows)
        r(d,(x+2,y+2,x+w-2,y+45),'#172239',8)
        r(d,(x+2,y+h-42,x+w-2,y+h-2),'#172239',8)
    t(d,(x+8,y+8),'06:28',10,b=True);t(d,(x+w-10,y+8),'● ▮',10,'#79e4b7',a='ra')
    t(d,(x+9,y+30),title,14,b=True)
    if kind=='home':
        for i,label in enumerate(rows):
            xx=x+9+(i%3)*55; yy=y+60+(i//3)*59
            r(d,(xx,yy,xx+50,yy+35),'#d54b76' if i==sel else '#374b69',6)
            t(d,(xx+25,yy+17),['✉','☎','▣','▧','♥','✦','●','▤','⌖'][i],15,b=True,a='mm')
            t(d,(xx+25,yy+40),label,10,a='ma')
    elif kind=='menu':
        rowh=min(27,181//max(1,len(rows)))
        for i,label in enumerate(rows):
            yy=y+53+i*rowh
            r(d,(x+8,yy,x+w-8,yy+rowh-3),'#cb4975' if i==sel else '#34415b',4)
            t(d,(x+13,yy+(rowh-3)/2),label,11,b=i==sel,a='lm')
    if kind=='view':
        if 'Kamera' in title:
            r(d,(x+44,y+h-61,x+w-44,y+h-39),'#c54869')
            t(d,(x+w/2,y+h-50),'Ambil foto',12,b=True,a='mm')
            t(d,(x+w/2,y+h-24),'R • balik  G • Galeri',10,b=True,a='mm')
        else:
            t(d,(x+w/2,y+47),'VIDEO CALL',11,'#b0ffec',b=True,a='ma')
            t(d,(x+w/2,y+h-24),foot,10,b=True,a='mm')
    else: t(d,(x+w/2,y+h-20),foot,10,'#bdc5da',a='mm')
    r(d,(x+62,y+h-7,x+w-62,y+h-4),'#9ba9bf',2)
def st(key,desc,screen):return (key,desc,screen)
def make(name,title,steps):
    frames=[]; durations=[]
    for i,(key,desc,screen) in enumerate(steps):
        for phase in range(4):
            im=Image.new('RGB',(W,H),'#0d1424');d=ImageDraw.Draw(im)
            t(d,(20,16),'CRPHONE  /  TUTORIAL',11,'#81d6c7',True)
            t(d,(20,43),title,21,b=True)
            t(d,(20,83),f'LANGKAH {i+1:02} / {len(steps):02}',11,'#a9bbd2',True)
            r(d,(20,109,307,158),'#ea537d' if phase==0 else '#973c62',8)
            t(d,(164,133),key,20,b=True,a='mm')
            for j,line in enumerate(wrap(desc,31)):t(d,(20,177+j*23),line,16,b=True)
            # Animate the actual transition from the preceding screen, then hold the result.
            if phase==0 and i>0:
                draw_screen(im,steps[i-1][2],phase)
            elif phase==1 and screen[0]=='home' and i>0 and steps[i-1][2][0]=='home':
                prev=steps[i-1][2][3]
                draw_screen(im,home((prev+1)%9),phase)
            elif phase==1 and key=='KETIK':
                a,b,rows_,sel_,foot_=screen
                draw_screen(im,(a,b,[rows_[0],rows_[-1][:5]+'▌'],sel_,foot_),phase)
            else:
                draw_screen(im,screen,phase)
            if key=='KLIK TENGAH' and phase>=2:
                crop=im.crop((395,39,588,316)).resize((198,284),Image.Resampling.NEAREST)
                landscape(im,(330,36,289,283))
                im.paste(crop,(375,36))
            if phase==1 and key in ('KLIK KIRI','KLIK KANAN','KLIK TENGAH','SCROLL'):
                d=ImageDraw.Draw(im)
                d.ellipse((584,286,610,312),outline='#f7d8e1',width=2)
                d.ellipse((590,292,604,306),fill='#ea537d')
            d=ImageDraw.Draw(im)
            for j in range(len(steps)):
                r(d,(20+j*min(22,287//len(steps)),298,33+j*min(22,287//len(steps)),303),'#83d6c4' if j<=i else '#34415b',2)
            t(d,(20,338),'Simulasi UI beta.16 • bukan rekaman gameplay',10,'#9ba9bf')
            frames.append(im.quantize(colors=48));durations.append([600,300,250,1850][phase])
    frames[0].save(OUT/(name+'.gif'),save_all=True,append_images=frames[1:],duration=durations,loop=0,optimize=True,disposal=1)
make('01-import','Impor modpack',[
st('UNDUH','Ambil file .mrpack dari halaman Releases.',panel('GitHub Releases',['CrPhone .mrpack','Complete ZIP','CrPhone JAR'],0)),
st('IMPORT','Buka Modrinth / Prism, pilih impor dari file.',panel('Launcher',['Buat instance','Impor dari file','Pilih versi'],1)),
st('PILIH FILE','Pilih CrPhone .mrpack; tunggu dependensi.',panel('Impor modpack',['CrPhone .mrpack','Unduh dependensi','Selesai'],0)),
st('PLAY','Jalankan instance Fabric 1.21.11.',panel('Instance CrPhone',['Fabric 1.21.11','CrPhone + dependensi','Play'],2))])
make('02-manual','Pasang manual',[
st('EKSTRAK','Ekstrak Complete ZIP; gunakan Fabric 1.21.11.',panel('Complete ZIP',['CrPhone JAR','install-dependencies.ps1','install-dependencies.py'],0)),
st('SALIN JAR','Salin CrPhone JAR ke mods instance.',panel('Instance / mods',['CrPhone JAR'],0)),
st('INSTALLER','Jalankan installer; pilih folder mods yang sama.',panel('Installer dependensi',['Pilih folder mods','Fabric API','Simple Voice Chat'],0)),
st('PLAY','Pastikan ketiga JAR tersedia; jalankan game.',panel('Instance / mods',['CrPhone JAR','Fabric API JAR','Simple Voice Chat JAR'],2))])
make('03-server','Pasang di server',[
st('STOP + BACKUP','Hentikan server dan backup world/config/mods.',panel('Panel server',['Stop server','Backup data','Folder mods'],0)),
st('UPLOAD','Upload ketiga JAR ke folder mods/.',panel('Server / mods',['CrPhone JAR','Fabric API JAR','Simple Voice Chat JAR'],2)),
st('START','Start untuk membuat config voicechat.',panel('Panel server',['Start','Console','Config'],0)),
st('UDP 24454','Cocokkan port config dengan alokasi UDP.',panel('Voice chat config',['port=24454','UDP dialokasikan','Restart jika diubah'],0)),
st('UJI 2 PLAYER','Join server dengan dua client berisi mod.',panel('Minecraft',['Client A','Client B','Tes chat dan panggilan'],2))])
make('04-controls','Buka dan kendalikan HP',[
st('Z','Tekan Z saat di dunia Minecraft.',blank()),
st('SCROLL','Gulir untuk memindahkan pilihan aplikasi.',home(1)),
st('KLIK KIRI','Konfirmasi aplikasi yang disorot.',menu('Panggil',['Fahs • Online','Alex • Offline'],0)),
st('KLIK KANAN','Kembali ke beranda HP.',home(1)),
st('KLIK TENGAH','Ubah ukuran HP. WASD tetap dapat digunakan.',home(1)),
st('Z','Sembunyikan HP untuk kembali ke game.',blank())])
make('05-contacts','Simpan kontak',[
st('Z + SCROLL','Buka HP, sorot aplikasi Kontak.',home(6)),
st('KLIK KIRI','Buka Kontak; pilih nama pemain.',menu('Kontak',['Fahs • Online','Alex • Offline'],0)),
st('KLIK KIRI','Simpan Fahs. Minta Fahs menyimpan balik.',menu('Kontak',['Fahs • Tersimpan','Alex • Offline'],0)),
st('KLIK KANAN','Kembali ke beranda setelah tersimpan.',home(6))])
make('06-messages','Kirim dan baca pesan',[
st('SCROLL','Sorot Pesan, lalu klik kiri.',home(0)),
st('KLIK KIRI','Pilih kontak tersimpan.',menu('Pesan',['Fahs','Alex'],0)),
st('KETIK','Tulis pesan di panel teks.',panel('Panel teks',['Tujuan: Fahs','Halo, Fahs!'],1,'Enter • kirim')),
st('ENTER','Kirim pesan ke Fahs.',menu('Pesan',['Fahs','Alex'],0)),
st('G','Buka Riwayat dari aplikasi Pesan.',menu('Riwayat',['Fahs: Halo juga!','Foto dari Fahs'],0)),
st('Z','Banner pesan dari teman muncul di HUD.',blank('Pesan baru • Fahs'))])
make('07-call','Panggilan video',[
st('SCROLL','Sorot Panggil lalu klik kiri.',home(1)),
st('KLIK KIRI','Pilih Fahs yang online dan tersimpan.',menu('Panggil',['Fahs • Online','Alex • Offline'],0)),
st('TUNGGU','Teman menerima pemberitahuan.',menu('Panggilan keluar',['Memanggil Fahs…'],0,'Tunggu jawaban')),
st('TERIMA VIDEO','Di HP penerima, klik kiri Terima video.',menu('Panggilan masuk',['Terima video','Delete • Akhiri'],0)),
st('R','Balik kamera saat panggilan berlangsung.',view('Fahs • Video call',True,'R • balik  G • kualitas')),
st('G','Ganti preset pengiriman saat panggilan.',view('Fahs • Video call',False,'TX 720p/60 • contoh')),
st('DELETE','Akhiri panggilan dengan Delete.',home(1))])
make('08-camera','Foto dan selfie',[
st('SCROLL','Sorot Kamera, lalu klik kiri.',home(2)),
st('KLIK KIRI','Preview kamera belakang memenuhi layar HP.',view('Kamera',False)),
st('R','Ganti ke kamera depan untuk selfie.',view('Kamera depan',True)),
st('KLIK KIRI','Ambil foto dari POV Minecraft.',menu('Hasil foto',['Simpan galeri','Posting foto','Kirim ke kontak','Ambil ulang','Jadikan avatar'],0)),
st('KLIK KIRI','Pilih Simpan untuk foto lokal.',menu('Hasil foto',['Simpan galeri','Posting foto','Kirim ke kontak','Ambil ulang','Jadikan avatar'],0,'Foto disimpan')),
st('G','Dari Kamera, tekan G untuk Galeri.',menu('Galeri',['Foto terbaru','Foto sebelumnya'],0))])
make('09-share','Bagikan foto dan feed',[
st('G','Buka Galeri dari aplikasi Kamera.',menu('Galeri',['Foto terbaru','Foto sebelumnya'],0)),
st('KLIK KIRI','Pilih foto untuk posting ke feed.',panel('Panel posting',['Foto terbaru','Privasi: Publik','Caption: Hari ini'],1)),
st('SCROLL','Pilih publik, kontak, atau pribadi.',panel('Panel posting',['Privasi: Publik','Privasi: Kontak','Privasi: Pribadi'],1)),
st('ENTER','Tulis caption; Enter untuk posting.',menu('Feed',['Xiero: Hari ini','Fahs: Halo!'],0)),
st('G','Di Galeri, G untuk kirim foto ke kontak.',panel('Panel kirim foto',['Tujuan: Fahs','Tab • ganti tujuan','Caption'],0)),
st('ENTER','Pastikan tujuan benar lalu kirim.',menu('Galeri',['Foto terbaru'],0))])
make('10-feed','Interaksi feed',[
st('SCROLL','Sorot Feed lalu klik kiri.',home(4)),
st('SCROLL','Pilih postingan pemain lain.',menu('Feed',['Fahs: Halo!','Xiero: Hari ini'],0)),
st('KLIK KIRI','Beri like pada postingan teman.',menu('Feed',['Fahs: Halo! ♥ 1','Xiero: Hari ini'],0)),
st('G','Tulis komentar pada postingan terpilih.',panel('Panel komentar',['Postingan Fahs','Keren!'],1,'Enter • kirim')),
st('ENTER','Kirim komentar ke feed.',menu('Feed',['Fahs: Halo! ♥ 1','Xiero: Hari ini'],0)),
st('DELETE','Sorot postingan sendiri untuk menghapus.',menu('Feed',['Fahs: Halo! ♥ 1','Xiero: Hari ini'],1))])
make('11-groups','Buat dan gunakan grup',[
st('SCROLL','Sorot Grup lalu klik kiri.',home(7)),
st('G','Jika belum ada grup, buka panel buat grup.',panel('Buat grup',['Nama grup: Teman'],0,'Enter • buat')),
st('ENTER','Simpan nama grup.',menu('Grup',['Teman'],0)),
st('G','Pilih grup, G untuk mengundang pemain.',panel('Undang anggota',['Nama pemain: Fahs'],0,'Enter • undang')),
st('ENTER','Kirim undangan; teman pilih untuk menerima.',menu('Undangan grup',['Teman'],0)),
st('KLIK KIRI','Pilih grup, ketik pesan, Enter.',panel('Panel pesan grup',['Grup: Teman','Halo semua!'],1,'Enter • kirim'))])
make('12-map','Bagikan koordinat',[
st('SCROLL','Sorot Peta, lalu klik kiri.',home(8)),
st('SCROLL','Pilih kontak untuk berbagi lokasi.',menu('Peta',['Fahs','Alex'],0)),
st('KLIK KIRI','Kirim posisi XYZ saat ini.',menu('Peta',['Fahs','Alex'],0,'Lokasi dikirim')),
st('G DI PESAN','Penerima buka Riwayat; pilih lokasi.',menu('Riwayat',['Lokasi dari Xiero'],0)),
st('KLIK KIRI','Lihat informasi lokasi yang dibagikan.',menu('Peta',['X: 120','Y: 64','Z: -85'],0,'Koordinat contoh'))])
make('13-settings','Tema dan kualitas video',[
st('SCROLL','Sorot Tema, lalu klik kiri.',home(5)),
st('KLIK KIRI','Pilih tema warna yang diinginkan.',menu('Tema',['Rose','Laguna','Iris','Ocean'],1)),
st('G','Dari aplikasi Tema, tekan G untuk Setelan.',menu('Setelan',['Warna UI','Volume','Mic (SVC)','Video','Blokir'],0)),
st('SCROLL','Sorot Video, lalu klik kiri.',menu('Setelan',['Warna UI','Volume','Mic (SVC)','Video','Blokir'],3)),
st('SCROLL','Pilih target, misalnya 1080p/60.',menu('Kualitas video',['Auto','360p/15','360p/30','480p/15','480p/30','720p/30','720p/60','1080p/30','1080p/60'],8)),
st('KLIK KIRI','Simpan preset; FPS aktual bergantung kondisi.',menu('Setelan',['Warna UI','Volume','Mic (SVC)','Video: 1080p/60','Blokir'],3))])
make('14-mic','Atur mikrofon',[
st('V','Buka pengaturan Simple Voice Chat.',panel('Simple Voice Chat',['Settings','Group','Mute'],0)),
st('SETTINGS','Pilih perangkat input mikrofon.',panel('Pengaturan suara',['Microphone','Speaker','Activation type'],0)),
st('TEST MIC','Coba bicara; atur aktivasi/volume.',panel('Pengaturan suara',['Mic: aktif','Push-to-talk / activation','Volume'],0)),
st('ESC','Kembali ke game dan uji panggilan.',view('Fahs • Video call',True,'SVC terhubung • contoh'))])
make('15-notifications','Notifikasi dan keybind',[
st('PESAN MASUK','Saat HP tertutup, banner nama pengirim muncul.',blank('Pesan baru • Fahs')),
st('PANGGILAN','Banner panggilan masuk tampil di HUD.',blank('Panggilan video • Fahs')),
st('Z','Buka HP untuk mengecek pesan/panggilan.',home(0)),
st('OPTIONS','Ubah keybind melalui Controls > Key Binds.',panel('Controls / Key Binds',['CrPhone','CrPhone: Z','Switch camera / selfie: R'],1)),
st('PILIH TOMBOL','Pilih aksi lalu tekan tombol pengganti.',panel('CrPhone keybind',['CrPhone: Z','Switch camera / selfie: R'],0))])

make('16-extra','Setelan tambahan',[
st('G DI TEMA','Buka Tema lalu G untuk Setelan.',menu('Setelan',['Warna UI','Volume dering: 60%','Mic (SVC)','Video','Blokir'],1)),
st('G / KLIK KIRI','Naikkan volume dering; setelah 100% kembali 20%.',menu('Setelan',['Warna UI','Volume dering: 80%','Mic (SVC)','Video','Blokir'],1)),
st('G DI KONTAK','Pilih kontak tersimpan lalu G untuk blokir.',menu('Kontak',['Fahs • Diblokir','Alex • Offline'],0)),
st('G LAGI','Tekan G lagi untuk membuka blokir.',menu('Kontak',['Fahs • Tersimpan','Alex • Offline'],0)),
st('KAMERA + FOTO','Ambil foto; sorot Jadikan avatar.',menu('Hasil foto',['Simpan galeri','Posting foto','Kirim ke kontak','Ambil ulang','Jadikan avatar'],4)),
st('KLIK KIRI','Konfirmasi foto profil.',home(2)),
st('DELETE DI GRUP','Sorot grup dan Delete untuk keluar.',menu('Grup',['Teman'],0))])

buttons=OUT/'buttons';buttons.mkdir(exist_ok=True)
for name,label,color in [('complete','↓  COMPLETE ZIP','#be3e67'),('modpack','↓  MODPACK .MRPACK','#226d70'),('releases','↗  SEMUA RILIS','#34466c'),('install','PEMASANGAN','#34466c'),('usage','TUTORIAL HP','#34466c'),('quality','VIDEO & MIC','#34466c'),('troubleshoot','BANTUAN','#34466c')]:
    font=ImageFont.truetype(B,18); w=int(font.getlength(label))+36
    im=Image.new('RGBA',(w,42));d=ImageDraw.Draw(im)
    d.rounded_rectangle((0,0,w-1,41),8,fill=color)
    d.text((w/2,21),label,font=font,fill='white',anchor='mm')
    im.save(buttons/(name+'.png'),optimize=True)
