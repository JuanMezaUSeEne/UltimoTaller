package audios;

import java.util.ArrayList;

public class PodcaStrat extends Reproduccion implements SiguienteTrack {

	public PodcaStrat() {
		super();
	}

	public static int señalar(ArrayList<Audio> playlist, Audio actual) {
		int minim= 100000000;
		for(int i = 0; i<playlist.size();i++) {
			if(playlist.get(i).getTipo().equals("podcast")) {
				if(actual.getatr2().equals(playlist.get(i).getatr2())){
					if(playlist.get(i).getNum() -actual.getNum() == 1 ) {
						System.out.println(i);
						return i;
					}else if(playlist.get(i).getNum() <= actual.getNum()) {minim = playlist.get(i).getNum();}
				}
			}
		}
		return minim;
		
	}


}
