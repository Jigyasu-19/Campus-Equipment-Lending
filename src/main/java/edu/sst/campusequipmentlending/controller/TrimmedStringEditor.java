package edu.sst.campusequipmentlending.controller;

import java.beans.PropertyEditorSupport;

final class TrimmedStringEditor extends PropertyEditorSupport {

	@Override
	public void setAsText(String text) {
		setValue(text == null ? null : text.strip());
	}
}
