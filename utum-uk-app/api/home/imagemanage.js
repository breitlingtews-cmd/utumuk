import request from '@/utils/request'
import store from "@/store";

import offline from "@/utils/offline";
export function selectImageByOptionsData(data) {

	return request({
		url: '/selectImageByOptions',
		method: 'post',
		params: data
	})

}