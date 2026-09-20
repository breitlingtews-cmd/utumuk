
export function useNavBar() {
  const back = () => {
	uni.navigateBack({
		delta:1
	})
}
return {
	back
}
}

	
