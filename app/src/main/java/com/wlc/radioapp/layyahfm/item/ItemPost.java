package com.wlc.radioapp.layyahfm.item;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class ItemPost implements Serializable{

	String id;
	String title;
	String type;
	Boolean isSections;
	ArrayList<ItemHomeSlider> arrayListBanner = new ArrayList<>();
	ArrayList<ItemCat> arrayListCategories = new ArrayList<>();
	ArrayList<ItemCountries> arrayListCountries = new ArrayList<>();
	ArrayList<ItemPodcasts> arrayListPodcasts = new ArrayList<>();

	ArrayList<ItemRadio> arrayListRadio = new ArrayList<>();
	ArrayList<ItemRadio> arrayListRecently = new ArrayList<>();
	ArrayList<ItemRadio> arrayListTrending = new ArrayList<>();

	public ItemPost(String id, String title, String type, Boolean isSections) {
		this.id = id;
		this.type = type;
		this.title = title;
		this.isSections = isSections;
	}

	public String getId() {
		return id;
	}

	public String getTitle() {
		return title;
	}

	public String getType() {
		return type;
	}

	public Boolean getIsSections() {
		return isSections;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public List<ItemHomeSlider> getArrayListBanner() {
		return arrayListBanner;
	}
	public void setArrayListBanner(List<ItemHomeSlider> arrayListBanner) {
        if (!this.arrayListBanner.isEmpty()){
            this.arrayListBanner.clear();
        }
		this.arrayListBanner.addAll(arrayListBanner);
	}

	public List<ItemCat> getArrayListCategories() {
		return arrayListCategories;
	}
	public void setArrayListCategories(List<ItemCat> arrayListCategories) {
        if (!this.arrayListCategories.isEmpty()){
            this.arrayListCategories.clear();
        }
		this.arrayListCategories.addAll(arrayListCategories);
	}

	public List<ItemCountries> getArrayListCountries() {
		return arrayListCountries;
	}
	public void setArrayListCountries(List<ItemCountries> arrayListCountries) {
        if (!this.arrayListCountries.isEmpty()){
            this.arrayListCountries.clear();
        }
		this.arrayListCountries.addAll(arrayListCountries);
	}

	public List<ItemPodcasts> getArrayListPodcasts() {
		return arrayListPodcasts;
	}
	public void setArrayListPodcasts(List<ItemPodcasts> arrayListPodcasts) {
        if (!this.arrayListPodcasts.isEmpty()){
            this.arrayListPodcasts.clear();
        }
		this.arrayListPodcasts.addAll(arrayListPodcasts);
	}

	public List<ItemRadio> getArrayListRadio() {
		return arrayListRadio;
	}
	public void setArrayListRadio(List<ItemRadio> arrayListRadio) {
        if (!this.arrayListRadio.isEmpty()){
            this.arrayListRadio.clear();
        }
		this.arrayListRadio.addAll(arrayListRadio);
	}

	public List<ItemRadio> getArrayListRecently() {
		return arrayListRecently;
	}
	public void setArrayListRecently(List<ItemRadio> arrayListRadio) {
        if (!this.arrayListRecently.isEmpty()){
            this.arrayListRecently.clear();
        }
		this.arrayListRecently.addAll(arrayListRadio);
	}

	public List<ItemRadio> getArrayListTrending() {
		return arrayListTrending;
	}
	public void setArrayListTrending(List<ItemRadio> arrayListRadio) {
        if (!this.arrayListTrending.isEmpty()){
            this.arrayListTrending.clear();
        }
		this.arrayListTrending.addAll(arrayListRadio);
	}
}